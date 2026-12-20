package com.campus.runner.service;

import com.campus.runner.common.BizException;
import com.campus.runner.common.ResultCode;
import com.campus.runner.vo.SliderCaptchaVO;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import javax.imageio.ImageIO;
import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Iterator;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 图像滑动验证码。
 *
 * <p>服务端生成带缺口的背景图和可拖动的拼图块，只把图片和缺口纵坐标发给前端；
 * 目标横坐标保存在内存中，验证时按像素容差校验并一次性消费。验证码用于注册和注销账户等敏感操作。
 */
@Service
public class SliderCaptchaService {

    public static final int CANVAS_WIDTH = 320;
    public static final int CANVAS_HEIGHT = 160;
    public static final int PUZZLE_SIZE = 52;
    public static final int MAX_OFFSET = CANVAS_WIDTH - PUZZLE_SIZE;
    public static final int EXPIRES_IN_SECONDS = 120;

    private static final int MIN_TARGET_X = 72;
    private static final int MAX_TARGET_X = MAX_OFFSET - 16;
    private static final int MIN_TARGET_Y = 16;
    private static final int MAX_TARGET_Y = CANVAS_HEIGHT - PUZZLE_SIZE - 16;
    private static final int TOLERANCE_PIXELS = 6;
    private static final int MAX_CHALLENGES = 5000;

    private final SecureRandom random = new SecureRandom();
    private final ConcurrentHashMap<String, Challenge> challenges = new ConcurrentHashMap<>();

    /**
     * 生成一组新的背景图、拼图块和一次性验证码 ID。
     */
    public SliderCaptchaVO createChallenge() {
        pruneExpired();
        makeRoomForNewChallenge();

        int targetX = MIN_TARGET_X + random.nextInt(MAX_TARGET_X - MIN_TARGET_X + 1);
        int targetY = MIN_TARGET_Y + random.nextInt(MAX_TARGET_Y - MIN_TARGET_Y + 1);

        BufferedImage background = generateBackground();
        BufferedImage puzzle = extractPuzzle(background, targetX, targetY);
        markGap(background, targetX, targetY);

        String captchaId = UUID.randomUUID().toString();
        challenges.put(captchaId, new Challenge(targetX, System.currentTimeMillis() + EXPIRES_IN_SECONDS * 1000L));

        SliderCaptchaVO vo = new SliderCaptchaVO();
        vo.setCaptchaId(captchaId);
        vo.setBackgroundImage(toPngDataUrl(background));
        vo.setPuzzleImage(toPngDataUrl(puzzle));
        vo.setCanvasWidth(CANVAS_WIDTH);
        vo.setCanvasHeight(CANVAS_HEIGHT);
        vo.setPuzzleWidth(PUZZLE_SIZE);
        vo.setPuzzleHeight(PUZZLE_SIZE);
        vo.setPuzzleY(targetY);
        vo.setMaxOffset(MAX_OFFSET);
        vo.setExpiresInSeconds(EXPIRES_IN_SECONDS);
        return vo;
    }

    /**
     * 校验滑块偏移量并消费该验证码；无论成功还是失败，同一个验证码都不能再次使用。
     *
     * @param captchaId 验证码 ID
     * @param offset    当前滑块横向偏移量（像素）
     */
    public void verifyAndConsume(String captchaId, Integer offset) {
        String id = StringUtils.hasText(captchaId) ? captchaId.trim() : null;
        if (id == null || offset == null) {
            throw new BizException(ResultCode.BAD_REQUEST, "请先完成滑动验证");
        }
        Challenge challenge = challenges.remove(id);
        if (challenge == null) {
            throw new BizException(ResultCode.BAD_REQUEST, "滑动验证已失效，请刷新后重试");
        }
        if (System.currentTimeMillis() > challenge.expiresAt()) {
            throw new BizException(ResultCode.BAD_REQUEST, "滑动验证已失效，请刷新后重试");
        }
        if (offset < 0 || offset > MAX_OFFSET || Math.abs(offset - challenge.targetX()) > TOLERANCE_PIXELS) {
            throw new BizException(ResultCode.BAD_REQUEST, "滑动验证失败，请重试");
        }
    }

    /**
     * 供 MockMvc 集成测试求解验证码使用；该方法只在服务端 Java 调用中可见，未通过任何 HTTP 接口暴露。
     */
    public int getTargetOffsetForTests(String captchaId) {
        Challenge challenge = captchaId == null ? null : challenges.get(captchaId);
        if (challenge == null) {
            throw new IllegalArgumentException("滑动验证码不存在或已被消费");
        }
        return challenge.targetX();
    }

    /**
     * 清理内存中的验证码，供测试隔离使用。
     */
    public void clearForTests() {
        challenges.clear();
    }

    private void pruneExpired() {
        long now = System.currentTimeMillis();
        challenges.entrySet().removeIf(entry -> entry.getValue().expiresAt() < now);
    }

    private void makeRoomForNewChallenge() {
        if (challenges.size() < MAX_CHALLENGES) {
            return;
        }
        Iterator<String> iterator = challenges.keySet().iterator();
        while (iterator.hasNext() && challenges.size() >= MAX_CHALLENGES) {
            iterator.next();
            iterator.remove();
        }
    }

    private BufferedImage generateBackground() {
        BufferedImage image = new BufferedImage(CANVAS_WIDTH, CANVAS_HEIGHT, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        try {
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color first = Color.getHSBColor(random.nextFloat(), 0.45f + random.nextFloat() * 0.25f,
                    0.78f + random.nextFloat() * 0.14f);
            Color second = Color.getHSBColor((random.nextFloat() + 0.25f) % 1f, 0.5f + random.nextFloat() * 0.3f,
                    0.68f + random.nextFloat() * 0.18f);
            g.setPaint(new GradientPaint(0, 0, first, CANVAS_WIDTH, CANVAS_HEIGHT, second));
            g.fillRect(0, 0, CANVAS_WIDTH, CANVAS_HEIGHT);

            for (int i = 0; i < 46; i++) {
                Color color = new Color(random.nextInt(256), random.nextInt(256), random.nextInt(256),
                        26 + random.nextInt(58));
                g.setColor(color);
                if (random.nextBoolean()) {
                    double w = 18 + random.nextDouble() * 86;
                    double h = 10 + random.nextDouble() * 54;
                    g.fill(new Ellipse2D.Double(random.nextDouble() * CANVAS_WIDTH - 12,
                            random.nextDouble() * CANVAS_HEIGHT - 10, w, h));
                } else {
                    g.setStroke(new BasicStroke(1.2f + random.nextFloat() * 2.8f));
                    g.draw(new Line2D.Double(random.nextDouble() * CANVAS_WIDTH, random.nextDouble() * CANVAS_HEIGHT,
                            random.nextDouble() * CANVAS_WIDTH, random.nextDouble() * CANVAS_HEIGHT));
                }
            }
            for (int i = 0; i < 24; i++) {
                g.setColor(new Color(random.nextInt(256), random.nextInt(256), random.nextInt(256), 35 + random.nextInt(60)));
                double w = 12 + random.nextDouble() * 64;
                double h = 12 + random.nextDouble() * 48;
                g.fill(new RoundRectangle2D.Double(random.nextDouble() * CANVAS_WIDTH, random.nextDouble() * CANVAS_HEIGHT,
                        w, h, 10, 10));
            }
        } finally {
            g.dispose();
        }
        return image;
    }

    private BufferedImage extractPuzzle(BufferedImage background, int targetX, int targetY) {
        BufferedImage puzzle = new BufferedImage(PUZZLE_SIZE, PUZZLE_SIZE, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = puzzle.createGraphics();
        try {
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Shape shape = puzzleShape();
            g.setClip(shape);
            g.drawImage(background, -targetX, -targetY, null);
            g.setClip(null);
            g.setComposite(AlphaComposite.SrcOver);
            g.setColor(new Color(255, 255, 255, 150));
            g.setStroke(new BasicStroke(1.5f));
            g.draw(shape);
        } finally {
            g.dispose();
        }
        return puzzle;
    }

    private void markGap(BufferedImage background, int targetX, int targetY) {
        Graphics2D g = background.createGraphics();
        try {
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Shape hole = new RoundRectangle2D.Double(targetX, targetY, PUZZLE_SIZE, PUZZLE_SIZE, 12, 12);
            g.setColor(new Color(15, 23, 42, 120));
            g.fill(hole);
            g.setColor(new Color(255, 255, 255, 195));
            g.setStroke(new BasicStroke(1.5f));
            g.draw(hole);
        } finally {
            g.dispose();
        }
    }

    private Shape puzzleShape() {
        return new RoundRectangle2D.Double(0, 0, PUZZLE_SIZE, PUZZLE_SIZE, 12, 12);
    }

    private String toPngDataUrl(BufferedImage image) {
        try (ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            if (!ImageIO.write(image, "png", output)) {
                throw new IOException("未找到 PNG 编码器");
            }
            return "data:image/png;base64," + Base64.getEncoder().encodeToString(output.toByteArray());
        } catch (IOException exception) {
            throw new IllegalStateException("生成滑动验证码图片失败", exception);
        }
    }

    private record Challenge(int targetX, long expiresAt) {
    }
}
