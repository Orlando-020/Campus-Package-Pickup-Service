import request from '@/utils/request'

/**
 * 查询所有启用的任务类型。
 */
export function getTaskTypeList() {
  return request.get('/api/task-type/list')
}
