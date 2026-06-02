import { useState } from 'react'
import { useParams, useNavigate } from 'react-router-dom'
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import {
  DndContext,
  DragOverlay,
  PointerSensor,
  useSensor,
  useSensors,
  closestCorners,
  type DragEndEvent,
  type DragStartEvent,
} from '@dnd-kit/core'
import { useDraggable, useDroppable } from '@dnd-kit/core'
import { CSS } from '@dnd-kit/utilities'
import { getProject, deleteProject, getProjectStats } from '../api/projects'
import { updateTask, deleteTask } from '../api/tasks'
import { getUsers } from '../api/users'
import { useAuthStore } from '../store/authStore'
import Button from '../components/ui/Button'
import TaskModal from '../components/ui/TaskModal'
import { PriorityBadge } from '../components/ui/Badge'
import type { Task, TaskStatus } from '../types'
import { Plus, Trash2, Pencil, ArrowLeft, ClipboardList, User, GripVertical } from 'lucide-react'

const STATUS_COLUMNS: { key: TaskStatus; label: string }[] = [
  { key: 'todo', label: 'Todo' },
  { key: 'in_progress', label: 'In Progress' },
  { key: 'done', label: 'Done' },
]

const STATUS_COLORS: Record<TaskStatus, string> = {
  todo: 'bg-gray-100 dark:bg-gray-700 text-gray-600 dark:text-gray-300',
  in_progress: 'bg-blue-100 dark:bg-blue-900/40 text-blue-700 dark:text-blue-300',
  done: 'bg-green-100 dark:bg-green-900/40 text-green-700 dark:text-green-300',
}

// ── Task card content (shared between draggable + overlay) ──────────────────
interface TaskCardContentProps {
  task: Task
  usersMap: Record<string, string>
  onEdit: (t: Task) => void
  onDelete: (id: string) => void
  onStatusChange: (taskId: string, status: TaskStatus) => void
  isDragging?: boolean
  dragHandleProps?: Record<string, any>
}

function TaskCardContent({
  task, usersMap, onEdit, onDelete, onStatusChange, isDragging, dragHandleProps,
}: TaskCardContentProps) {
  return (
    <div
      className={`bg-white dark:bg-gray-900 rounded-lg border border-gray-200 dark:border-gray-700 p-3 shadow-sm transition-shadow ${
        isDragging ? 'opacity-50' : 'hover:shadow-md'
      }`}
    >
      <div className="flex items-start justify-between gap-2">
        <div className="flex items-start gap-1.5 min-w-0">
          <span
            {...dragHandleProps}
            className="mt-0.5 shrink-0 text-gray-300 dark:text-gray-600 hover:text-gray-500 dark:hover:text-gray-400 cursor-grab active:cursor-grabbing touch-none"
          >
            <GripVertical size={14} />
          </span>
          <p className="text-sm font-medium text-gray-900 dark:text-white leading-snug truncate">{task.title}</p>
        </div>
        <div className="flex gap-1 shrink-0">
          <button
            onClick={() => onEdit(task)}
            className="text-gray-400 hover:text-indigo-600 dark:hover:text-indigo-400 transition-colors"
          >
            <Pencil size={13} />
          </button>
          <button
            onClick={() => onDelete(task.id)}
            className="text-gray-400 hover:text-red-500 transition-colors"
          >
            <Trash2 size={13} />
          </button>
        </div>
      </div>
      {task.description && (
        <p className="text-xs text-gray-500 dark:text-gray-400 mt-1 line-clamp-2 ml-5">{task.description}</p>
      )}
      <div className="flex items-center gap-1.5 mt-2 flex-wrap ml-5">
        <PriorityBadge priority={task.priority} />
        {task.dueDate && (
          <span className="text-xs text-gray-400 dark:text-gray-500">{task.dueDate}</span>
        )}
      </div>
      {task.assigneeId && (
        <div className="flex items-center gap-1 mt-2 ml-5">
          <User size={11} className="text-gray-400" />
          <span className="text-xs text-gray-500 dark:text-gray-400">
            {usersMap[task.assigneeId] ?? 'Unknown'}
          </span>
        </div>
      )}
      <select
        value={task.status}
        onChange={(e) => onStatusChange(task.id, e.target.value as TaskStatus)}
        className="mt-2 w-full text-xs rounded border border-gray-200 dark:border-gray-600 px-2 py-1 focus:outline-none focus:ring-1 focus:ring-indigo-400 bg-gray-50 dark:bg-gray-800 text-gray-700 dark:text-gray-300"
      >
        <option value="todo">Todo</option>
        <option value="in_progress">In Progress</option>
        <option value="done">Done</option>
      </select>
    </div>
  )
}

// ── Draggable task card ─────────────────────────────────────────────────────
function DraggableTaskCard(props: Omit<TaskCardContentProps, 'isDragging' | 'dragHandleProps'>) {
  const { attributes, listeners, setNodeRef, transform, isDragging } = useDraggable({
    id: props.task.id,
    data: { task: props.task },
  })

  return (
    <div
      ref={setNodeRef}
      style={{ transform: CSS.Translate.toString(transform) }}
    >
      <TaskCardContent {...props} isDragging={isDragging} dragHandleProps={{ ...listeners, ...attributes }} />
    </div>
  )
}

// ── Droppable column ────────────────────────────────────────────────────────
interface DroppableColumnProps {
  col: { key: TaskStatus; label: string }
  tasks: Task[]
  usersMap: Record<string, string>
  onEdit: (t: Task) => void
  onDelete: (id: string) => void
  onStatusChange: (taskId: string, status: TaskStatus) => void
}

function DroppableColumn({ col, tasks, usersMap, onEdit, onDelete, onStatusChange }: DroppableColumnProps) {
  const { setNodeRef, isOver } = useDroppable({ id: col.key })

  return (
    <div
      ref={setNodeRef}
      className={`rounded-xl p-3 transition-colors ${
        isOver
          ? 'bg-indigo-50 dark:bg-indigo-900/20 ring-2 ring-indigo-300 dark:ring-indigo-600'
          : 'bg-gray-100 dark:bg-gray-800/60'
      }`}
    >
      <div className="flex items-center justify-between mb-3">
        <h3 className="text-sm font-semibold text-gray-700 dark:text-gray-200">{col.label}</h3>
        <span className="text-xs text-gray-400 bg-white dark:bg-gray-700 dark:text-gray-300 rounded-full px-2 py-0.5">
          {tasks.length}
        </span>
      </div>
      <div className="flex flex-col gap-2 min-h-[60px]">
        {tasks.length === 0 && (
          <div className="text-center py-6 text-gray-300 dark:text-gray-600 text-xs">
            <ClipboardList size={20} className="mx-auto mb-1 opacity-50" />
            No tasks
          </div>
        )}
        {tasks.map((task) => (
          <DraggableTaskCard
            key={task.id}
            task={task}
            usersMap={usersMap}
            onEdit={onEdit}
            onDelete={onDelete}
            onStatusChange={onStatusChange}
          />
        ))}
      </div>
    </div>
  )
}

// ── Main page ───────────────────────────────────────────────────────────────
export default function ProjectDetailPage() {
  const { id } = useParams<{ id: string }>()
  const navigate = useNavigate()
  const queryClient = useQueryClient()
  const user = useAuthStore((s) => s.user)

  const [taskModalOpen, setTaskModalOpen] = useState(false)
  const [editingTask, setEditingTask] = useState<Task | null>(null)
  const [statusFilter, setStatusFilter] = useState<TaskStatus | 'all'>('all')
  const [assigneeFilter, setAssigneeFilter] = useState<string>('all')
  const [activeTask, setActiveTask] = useState<Task | null>(null)

  const sensors = useSensors(
    useSensor(PointerSensor, { activationConstraint: { distance: 8 } })
  )

  const { data: project, isLoading, error } = useQuery({
    queryKey: ['project', id],
    queryFn: () => getProject(id!),
    enabled: !!id,
  })

  const { data: stats } = useQuery({
    queryKey: ['project-stats', id],
    queryFn: () => getProjectStats(id!),
    enabled: !!id,
  })

  const { data: users = [] } = useQuery({
    queryKey: ['users'],
    queryFn: getUsers,
    staleTime: 60_000,
  })

  const usersMap = Object.fromEntries(users.map((u) => [u.id, u.name]))

  const deleteProjMutation = useMutation({
    mutationFn: () => deleteProject(id!),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['projects'] })
      navigate('/projects')
    },
  })

  const updateStatusMutation = useMutation({
    mutationFn: ({ taskId, status }: { taskId: string; status: TaskStatus }) =>
      updateTask(taskId, { status }),
    onMutate: async ({ taskId, status }) => {
      await queryClient.cancelQueries({ queryKey: ['project', id] })
      const previous = queryClient.getQueryData(['project', id])
      queryClient.setQueryData(['project', id], (old: any) => ({
        ...old,
        tasks: old.tasks.map((t: Task) => t.id === taskId ? { ...t, status } : t),
      }))
      return { previous }
    },
    onError: (_err, _vars, ctx) => {
      queryClient.setQueryData(['project', id], ctx?.previous)
    },
    onSettled: () => {
      queryClient.invalidateQueries({ queryKey: ['project', id] })
      queryClient.invalidateQueries({ queryKey: ['project-stats', id] })
    },
  })

  const deleteTaskMutation = useMutation({
    mutationFn: deleteTask,
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['project', id] })
      queryClient.invalidateQueries({ queryKey: ['project-stats', id] })
    },
  })

  const handleDragStart = (event: DragStartEvent) => {
    const task = project?.tasks.find((t) => t.id === event.active.id)
    setActiveTask(task ?? null)
  }

  const handleDragEnd = (event: DragEndEvent) => {
    setActiveTask(null)
    const { active, over } = event
    if (!over) return
    const taskId = active.id as string
    const newStatus = over.id as TaskStatus
    const task = project?.tasks.find((t) => t.id === taskId)
    if (task && task.status !== newStatus) {
      updateStatusMutation.mutate({ taskId, status: newStatus })
    }
  }

  if (isLoading) return (
    <div className="flex items-center justify-center h-64">
      <div className="h-8 w-8 border-4 border-indigo-600 border-t-transparent rounded-full animate-spin" />
    </div>
  )

  if (error || !project) return (
    <div className="text-center py-16 text-red-500">Project not found.</div>
  )

  const isOwner = project.ownerId === user?.id

  const filteredTasks = project.tasks.filter((t) => {
    const statusOk = statusFilter === 'all' || t.status === statusFilter
    const assigneeOk = assigneeFilter === 'all'
      ? true
      : assigneeFilter === 'unassigned'
        ? t.assigneeId === null
        : t.assigneeId === assigneeFilter
    return statusOk && assigneeOk
  })

  const tasksByStatus = STATUS_COLUMNS.reduce((acc, col) => {
    acc[col.key] = filteredTasks.filter((t) => t.status === col.key)
    return acc
  }, {} as Record<TaskStatus, Task[]>)

  const assigneeIds = [...new Set(project.tasks.map((t) => t.assigneeId).filter(Boolean))] as string[]

  const cardHandlers = {
    onEdit: (t: Task) => { setEditingTask(t); setTaskModalOpen(true) },
    onDelete: (taskId: string) => deleteTaskMutation.mutate(taskId),
    onStatusChange: (taskId: string, status: TaskStatus) =>
      updateStatusMutation.mutate({ taskId, status }),
  }

  return (
    <>
      {/* Header */}
      <div className="mb-6">
        <button
          onClick={() => navigate('/projects')}
          className="flex items-center gap-1 text-sm text-gray-500 dark:text-gray-400 hover:text-gray-800 dark:hover:text-white mb-4 transition-colors"
        >
          <ArrowLeft size={14} /> Back to Projects
        </button>
        <div className="flex items-start justify-between gap-4">
          <div className="min-w-0">
            <h1 className="text-2xl font-bold text-gray-900 dark:text-white truncate">{project.name}</h1>
            {project.description && (
              <p className="text-gray-500 dark:text-gray-400 mt-1">{project.description}</p>
            )}
          </div>
          <div className="flex gap-2 shrink-0">
            <Button onClick={() => { setEditingTask(null); setTaskModalOpen(true) }}>
              <Plus size={16} /> Add Task
            </Button>
            {isOwner && (
              <Button
                variant="danger"
                size="sm"
                onClick={() => {
                  if (confirm('Delete project and all tasks?')) deleteProjMutation.mutate()
                }}
              >
                <Trash2 size={14} />
              </Button>
            )}
          </div>
        </div>
      </div>

      {/* Stats */}
      {stats && (
        <div className="flex flex-wrap gap-3 mb-6">
          <div className="flex items-center gap-2 bg-white dark:bg-gray-800 border border-gray-200 dark:border-gray-700 rounded-lg px-3 py-2">
            <span className="text-xs text-gray-500 dark:text-gray-400">Total</span>
            <span className="text-sm font-semibold text-gray-900 dark:text-white">{stats.total}</span>
          </div>
          {STATUS_COLUMNS.map((col) => (
            <div key={col.key} className={`flex items-center gap-2 rounded-lg px-3 py-2 ${STATUS_COLORS[col.key]}`}>
              <span className="text-xs capitalize">{col.label}</span>
              <span className="text-sm font-semibold">{stats.byStatus[col.key] ?? 0}</span>
            </div>
          ))}
        </div>
      )}

      {/* Filters */}
      <div className="flex flex-wrap gap-2 mb-6">
        {(['all', 'todo', 'in_progress', 'done'] as const).map((s) => (
          <button
            key={s}
            onClick={() => setStatusFilter(s)}
            className={`px-3 py-1.5 rounded-full text-xs font-medium transition-colors ${
              statusFilter === s
                ? 'bg-indigo-600 text-white'
                : 'bg-white dark:bg-gray-800 border border-gray-200 dark:border-gray-700 text-gray-600 dark:text-gray-300 hover:border-indigo-300'
            }`}
          >
            {s === 'all' ? 'All Status' : s.replace('_', ' ')}
          </button>
        ))}
        {assigneeIds.length > 0 && (
          <>
            <button
              onClick={() => setAssigneeFilter('all')}
              className={`px-3 py-1.5 rounded-full text-xs font-medium transition-colors ${
                assigneeFilter === 'all'
                  ? 'bg-violet-600 text-white'
                  : 'bg-white dark:bg-gray-800 border border-gray-200 dark:border-gray-700 text-gray-600 dark:text-gray-300 hover:border-violet-300'
              }`}
            >
              All Assignees
            </button>
            <button
              onClick={() => setAssigneeFilter('unassigned')}
              className={`px-3 py-1.5 rounded-full text-xs font-medium transition-colors ${
                assigneeFilter === 'unassigned'
                  ? 'bg-violet-600 text-white'
                  : 'bg-white dark:bg-gray-800 border border-gray-200 dark:border-gray-700 text-gray-600 dark:text-gray-300 hover:border-violet-300'
              }`}
            >
              Unassigned
            </button>
            {assigneeIds.map((aid) => (
              <button
                key={aid}
                onClick={() => setAssigneeFilter(aid)}
                className={`px-3 py-1.5 rounded-full text-xs font-medium transition-colors ${
                  assigneeFilter === aid
                    ? 'bg-violet-600 text-white'
                    : 'bg-white dark:bg-gray-800 border border-gray-200 dark:border-gray-700 text-gray-600 dark:text-gray-300 hover:border-violet-300'
                }`}
              >
                {usersMap[aid] ?? 'Unknown'}
              </button>
            ))}
          </>
        )}
      </div>

      {/* Kanban board */}
      <DndContext
        sensors={sensors}
        collisionDetection={closestCorners}
        onDragStart={handleDragStart}
        onDragEnd={handleDragEnd}
      >
        <div className="grid grid-cols-1 sm:grid-cols-3 gap-4">
          {STATUS_COLUMNS.map((col) => (
            <DroppableColumn
              key={col.key}
              col={col}
              tasks={tasksByStatus[col.key]}
              usersMap={usersMap}
              {...cardHandlers}
            />
          ))}
        </div>

        <DragOverlay>
          {activeTask && (
            <div className="rotate-2 shadow-2xl opacity-95">
              <TaskCardContent
                task={activeTask}
                usersMap={usersMap}
                onEdit={() => {}}
                onDelete={() => {}}
                onStatusChange={() => {}}
              />
            </div>
          )}
        </DragOverlay>
      </DndContext>

      <TaskModal
        open={taskModalOpen}
        onClose={() => { setTaskModalOpen(false); setEditingTask(null) }}
        projectId={id!}
        task={editingTask}
      />
    </>
  )
}
