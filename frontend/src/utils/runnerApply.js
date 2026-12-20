import { ElMessageBox } from 'element-plus'

/**
 * 申请成为接单方必须提供电话：资料中已有电话时直接使用，否则弹出输入框收集。
 * 用户取消时返回 null。
 */
export async function askRunnerPhone(userStore) {
  const existing = (userStore.userInfo?.phone || '').trim()
  if (existing) {
    return existing
  }
  try {
    const { value } = await ElMessageBox.prompt(
      '申请成为跑腿员必须提供联系电话，请填写常用电话，方便管理员在必要时联系你。',
      '填写联系电话',
      {
        confirmButtonText: '提交申请',
        cancelButtonText: '取消',
        inputPlaceholder: '请输入联系电话',
        inputValidator: (input) => {
          const text = (input || '').trim()
          if (!text) return '请填写联系电话'
          if (text.length > 20) return '联系电话不能超过 20 个字符'
          return true
        },
      },
    )
    return value.trim()
  } catch {
    return null
  }
}
