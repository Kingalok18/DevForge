import { Component, OnInit } from '@angular/core';
import { OidcSecurityService } from 'angular-auth-oidc-client';
import { DevforgeService } from '../../services/devforge.service';

type Tab = 'projects' | 'profile' | 'matching' | 'contributions' | 'mentorship';

@Component({
  selector: 'app-home-page',
  templateUrl: './home-page.component.html',
  styleUrls: ['./home-page.component.css']
})
export class HomePageComponent implements OnInit {
  activeTab: Tab = 'projects';
  isAuthenticated = false;
  userId = '';
  loading = false;
  error = '';

  // Projects
  projects: any[] = [];
  newProject = { title: '', description: '', status: 'OPEN' };
  showCreateProject = false;

  // Profile
  profile: any = null;
  editProfile = { bio: '', experienceLevel: 'MID', availabilityHoursPerWeek: 10 };
  newSkill = { skillName: '', proficiency: 'INTERMEDIATE' };

  // Matching
  myRecommendations: any[] = [];

  // Contributions
  projectIdForContrib = '';
  milestones: any[] = [];
  newMilestone = { title: '', description: '', dueDate: '' };
  selectedMilestoneId = '';
  newTask = { title: '', description: '' };

  // Mentorship
  mentors: any[] = [];
  mentorData = { specialties: '', maxMentees: 3 };
  mentorRequest = { mentorId: '', requestMessage: '' };

  constructor(
    private oidcSvc: OidcSecurityService,
    private api: DevforgeService
  ) {}

  ngOnInit(): void {
    this.oidcSvc.checkAuth().subscribe(({ isAuthenticated, userData }) => {
      this.isAuthenticated = isAuthenticated;
      this.userId = userData?.sub || '';
      if (isAuthenticated) {
        this.loadProjects();
        this.loadProfile();
      }
    });
  }

  setTab(tab: Tab): void {
    this.activeTab = tab;
    this.error = '';
    if (tab === 'projects') this.loadProjects();
    else if (tab === 'profile') this.loadProfile();
    else if (tab === 'matching' && this.userId) this.loadMyRecommendations();
    else if (tab === 'mentorship') this.loadMentors();
  }

  // ─── Projects ───
  loadProjects(): void {
    this.loading = true;
    this.api.getProjects().subscribe({
      next: (data) => { this.projects = data; this.loading = false; },
      error: (e) => { this.error = 'Failed to load projects: ' + e.message; this.loading = false; }
    });
  }

  submitCreateProject(): void {
    this.api.createProject(this.newProject).subscribe({
      next: () => {
        this.showCreateProject = false;
        this.newProject = { title: '', description: '', status: 'OPEN' };
        this.loadProjects();
      },
      error: (e) => { this.error = 'Failed to create project: ' + e.message; }
    });
  }

  applyToProject(projectId: string): void {
    const msg = prompt('Enter your application message:');
    if (!msg) return;
    this.api.applyToProject(projectId, { message: msg }).subscribe({
      next: () => alert('Application submitted!'),
      error: (e) => { this.error = 'Failed to apply: ' + e.message; }
    });
  }

  // ─── Profile ───
  loadProfile(): void {
    this.loading = true;
    this.api.getMyProfile().subscribe({
      next: (data) => {
        this.profile = data;
        this.editProfile = {
          bio: data.bio || '',
          experienceLevel: data.experienceLevel || 'MID',
          availabilityHoursPerWeek: data.availabilityHoursPerWeek || 10
        };
        this.loading = false;
      },
      error: (e) => { this.error = 'Failed to load profile: ' + e.message; this.loading = false; }
    });
  }

  saveProfile(): void {
    this.api.updateProfile(this.editProfile).subscribe({
      next: () => { alert('Profile updated!'); this.loadProfile(); },
      error: (e) => { this.error = 'Failed to update profile: ' + e.message; }
    });
  }

  addSkill(): void {
    if (!this.newSkill.skillName) return;
    this.api.addSkills([this.newSkill]).subscribe({
      next: () => { this.newSkill = { skillName: '', proficiency: 'INTERMEDIATE' }; this.loadProfile(); },
      error: (e) => { this.error = 'Failed to add skill: ' + e.message; }
    });
  }

  // ─── Matching ───
  loadMyRecommendations(): void {
    if (!this.userId) return;
    this.loading = true;
    this.api.getUserRecommendations(this.userId).subscribe({
      next: (data) => { this.myRecommendations = data; this.loading = false; },
      error: (e) => { this.error = 'Failed to load recommendations: ' + e.message; this.loading = false; }
    });
  }

  // ─── Contributions ───
  loadMilestones(): void {
    if (!this.projectIdForContrib) return;
    this.loading = true;
    this.api.getMilestones(this.projectIdForContrib).subscribe({
      next: (data) => { this.milestones = data; this.loading = false; },
      error: (e) => { this.error = 'Failed to load milestones: ' + e.message; this.loading = false; }
    });
  }

  createMilestone(): void {
    this.api.createMilestone(this.projectIdForContrib, this.newMilestone).subscribe({
      next: () => { this.newMilestone = { title: '', description: '', dueDate: '' }; this.loadMilestones(); },
      error: (e) => { this.error = 'Failed to create milestone: ' + e.message; }
    });
  }

  createTask(): void {
    if (!this.selectedMilestoneId) return;
    this.api.createTask(this.selectedMilestoneId, this.newTask).subscribe({
      next: () => { this.newTask = { title: '', description: '' }; this.loadMilestones(); },
      error: (e) => { this.error = 'Failed to create task: ' + e.message; }
    });
  }

  updateTaskStatus(taskId: string, status: string): void {
    this.api.updateTaskStatus(taskId, status).subscribe({
      next: () => this.loadMilestones(),
      error: (e) => { this.error = 'Failed to update task: ' + e.message; }
    });
  }

  // ─── Mentorship ───
  loadMentors(): void {
    this.loading = true;
    this.api.getMentors().subscribe({
      next: (data) => { this.mentors = data; this.loading = false; },
      error: (e) => { this.error = 'Failed to load mentors: ' + e.message; this.loading = false; }
    });
  }

  registerMentor(): void {
    const data = {
      specialties: this.mentorData.specialties,
      maxMentees: this.mentorData.maxMentees
    };
    this.api.registerAsMentor(data).subscribe({
      next: () => alert('Registered as mentor!'),
      error: (e) => { this.error = 'Failed to register: ' + e.message; }
    });
  }

  sendMentorRequest(): void {
    this.api.requestMentorship(this.mentorRequest).subscribe({
      next: () => alert('Mentorship request sent!'),
      error: (e) => { this.error = 'Failed to send request: ' + e.message; }
    });
  }
}
