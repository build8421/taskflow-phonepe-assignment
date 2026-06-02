import { clsx } from 'clsx'
import type { TaskPriority, TaskStatus } from '../../types'

const statusStyles: Record<TaskStatus, string> = {
  todo: 'bg-gray-100 dark:bg-gray-700 text-gray-700 dark:text-gray-300',
  in_progress: 'bg-blue-100 dark:bg-blue-900/40 text-blue-700 dark:text-blue-300',
  done: 'bg-green-100 dark:bg-green-900/40 text-green-700 dark:text-green-300',
}

const statusLabels: Record<TaskStatus, string> = {
  todo: 'Todo',
  in_progress: 'In Progress',
  done: 'Done',
}

const priorityStyles: Record<TaskPriority, string> = {
  low: 'bg-gray-100 dark:bg-gray-700 text-gray-600 dark:text-gray-300',
  medium: 'bg-yellow-100 dark:bg-yellow-900/40 text-yellow-700 dark:text-yellow-300',
  high: 'bg-red-100 dark:bg-red-900/40 text-red-700 dark:text-red-300',
}

export function StatusBadge({ status }: { status: TaskStatus }) {
  return (
    <span className={clsx('px-2 py-0.5 rounded-full text-xs font-medium', statusStyles[status])}>
      {statusLabels[status]}
    </span>
  )
}

export function PriorityBadge({ priority }: { priority: TaskPriority }) {
  return (
    <span className={clsx('px-2 py-0.5 rounded-full text-xs font-medium capitalize', priorityStyles[priority])}>
      {priority}
    </span>
  )
}
