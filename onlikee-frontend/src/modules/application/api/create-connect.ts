import { post } from '@/api'

export interface ConnectApplicationRequest {
  appName: string
  appUrl: string
  visibility: string
  appDescription: string
}

export interface ConnectApplicationResponse {
  appUrl: string
}

export interface VerifyConnectApplicationRequest {
  appUrl: string
}

export interface VerifyConnectApplicationResponse {
  expiresAt: number
}

export const verifyConnectApplication = (request: VerifyConnectApplicationRequest) => {
  return post<VerifyConnectApplicationResponse>('/application/create/connect/verify', request, {
    withCredentials: true,
  })
}

export const applicationCreateConnect = (request: ConnectApplicationRequest) => {
  return post<ConnectApplicationResponse>('/application/create/connect', request, {
    withCredentials: true,
  })
}
