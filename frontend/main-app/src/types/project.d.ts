export interface Project {
  id: string
  code: string
  name: string
  description: string
  subAppEntry: string
  activeRule: string
  enabled: boolean
  createdAt: string
  updatedAt: string
}

export interface CreateProjectRequest {
  code: string
  name: string
  description?: string
  subAppEntry: string
  activeRule: string
  enabled?: boolean
}

export interface UpdateProjectRequest {
  name?: string
  description?: string
  subAppEntry?: string
  activeRule?: string
  enabled?: boolean
}
