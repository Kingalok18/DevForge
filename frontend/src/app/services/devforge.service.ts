import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { OidcSecurityService } from 'angular-auth-oidc-client';
import { Observable } from 'rxjs';

const API_BASE = 'http://localhost:9000/api';

@Injectable({ providedIn: 'root' })
export class DevforgeService {

  constructor(private http: HttpClient, private oidcSvc: OidcSecurityService) {}

  private authHeaders(): HttpHeaders {
    const token = this.oidcSvc.getAccessToken();
    return new HttpHeaders({ Authorization: `Bearer ${token}` });
  }

  // ─────── User Service ───────
  getMyProfile(): Observable<any> {
    return this.http.get(`${API_BASE}/users/profile`, { headers: this.authHeaders() });
  }

  updateProfile(data: any): Observable<any> {
    return this.http.put(`${API_BASE}/users/profile`, data, { headers: this.authHeaders() });
  }

  addSkills(skills: any[]): Observable<any> {
    return this.http.post(`${API_BASE}/users/skills`, skills, { headers: this.authHeaders() });
  }

  getUserById(id: string): Observable<any> {
    return this.http.get(`${API_BASE}/users/${id}`, { headers: this.authHeaders() });
  }

  // ─────── Project Service ───────
  getProjects(status?: string): Observable<any> {
    const params = status ? `?status=${status}` : '';
    return this.http.get(`${API_BASE}/projects${params}`, { headers: this.authHeaders() });
  }

  createProject(project: any): Observable<any> {
    return this.http.post(`${API_BASE}/projects`, project, { headers: this.authHeaders() });
  }

  getProjectById(id: string): Observable<any> {
    return this.http.get(`${API_BASE}/projects/${id}`, { headers: this.authHeaders() });
  }

  addRole(projectId: string, role: any): Observable<any> {
    return this.http.post(`${API_BASE}/projects/${projectId}/roles`, role, { headers: this.authHeaders() });
  }

  applyToProject(projectId: string, application: any): Observable<any> {
    return this.http.post(`${API_BASE}/projects/${projectId}/apply`, application, { headers: this.authHeaders() });
  }

  updateApplication(projectId: string, appId: string, status: string): Observable<any> {
    return this.http.put(`${API_BASE}/projects/${projectId}/applications/${appId}`, { status }, { headers: this.authHeaders() });
  }

  // ─────── Matching Service ───────
  getProjectRecommendations(projectId: string): Observable<any> {
    return this.http.get(`${API_BASE}/matching/projects/${projectId}/recommendations`, { headers: this.authHeaders() });
  }

  getUserRecommendations(userId: string): Observable<any> {
    return this.http.get(`${API_BASE}/matching/users/${userId}/recommendations`, { headers: this.authHeaders() });
  }

  // ─────── Contribution Service ───────
  createMilestone(projectId: string, data: any): Observable<any> {
    return this.http.post(`${API_BASE}/contributions/projects/${projectId}/milestones`, data, { headers: this.authHeaders() });
  }

  getMilestones(projectId: string): Observable<any> {
    return this.http.get(`${API_BASE}/contributions/projects/${projectId}/milestones`, { headers: this.authHeaders() });
  }

  createTask(milestoneId: string, data: any): Observable<any> {
    return this.http.post(`${API_BASE}/contributions/milestones/${milestoneId}/tasks`, data, { headers: this.authHeaders() });
  }

  updateTaskStatus(taskId: string, status: string): Observable<any> {
    return this.http.put(`${API_BASE}/contributions/tasks/${taskId}/status`, { status }, { headers: this.authHeaders() });
  }

  approveTask(taskId: string): Observable<any> {
    return this.http.post(`${API_BASE}/contributions/tasks/${taskId}/approve`, {}, { headers: this.authHeaders() });
  }

  // ─────── Mentorship Service ───────
  getMentors(): Observable<any> {
    return this.http.get(`${API_BASE}/mentorship/mentors`, { headers: this.authHeaders() });
  }

  registerAsMentor(data: any): Observable<any> {
    return this.http.post(`${API_BASE}/mentorship/register`, data, { headers: this.authHeaders() });
  }

  requestMentorship(data: any): Observable<any> {
    return this.http.post(`${API_BASE}/mentorship/request`, data, { headers: this.authHeaders() });
  }

  submitProjectReview(projectId: string, data: any): Observable<any> {
    return this.http.post(`${API_BASE}/mentorship/projects/${projectId}/review`, data, { headers: this.authHeaders() });
  }
}
