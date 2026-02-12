import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { UserService } from '@core/services/user.service';
import { AuthService } from '@core/services/auth.service';
import { User, RegisterRequest } from '@core/models/user.model';
import { fadeIn, staggerList, slideUp } from '@core/animations/animations';

@Component({
  selector: 'app-user-management',
  templateUrl: './user-management.component.html',
  styleUrls: ['./user-management.component.scss'],
  animations: [fadeIn, staggerList, slideUp]
})
export class UserManagementComponent implements OnInit {
  users: User[] = [];
  isLoading = false;
  showRegistrationForm = false;
  registrationForm: FormGroup;
  isSubmitting = false;
  errorMessage = '';
  successMessage = '';

  constructor(
    private userService: UserService,
    private authService: AuthService,
    private fb: FormBuilder
  ) {
    this.registrationForm = this.fb.group({
      username: ['', [Validators.required, Validators.minLength(3)]],
      email: ['', [Validators.required, Validators.email]],
      password: ['', [Validators.required, Validators.minLength(6)]],
      firstName: ['', [Validators.required]],
      lastName: ['', [Validators.required]],
      role: ['USER', [Validators.required]],
      companyName: ['']
    });
  }

  ngOnInit(): void {
    this.loadUsers();
  }

  loadUsers(): void {
    this.isLoading = true;
    this.userService.getUsers().subscribe({
      next: (users) => {
        this.users = users;
        this.isLoading = false;
      },
      error: (error) => {
        console.error('Error loading users:', error);
        this.isLoading = false;
      }
    });
  }

  toggleRegistrationForm(): void {
    this.showRegistrationForm = !this.showRegistrationForm;
    if (!this.showRegistrationForm) {
      this.registrationForm.reset();
      this.errorMessage = '';
      this.successMessage = '';
    }
  }

  onSubmitRegistration(): void {
    if (this.registrationForm.invalid) {
      return;
    }

    this.isSubmitting = true;
    this.errorMessage = '';
    this.successMessage = '';

    const registrationData: RegisterRequest = this.registrationForm.value;
    this.authService.register(registrationData).subscribe({
      next: () => {
        this.isSubmitting = false;
        this.successMessage = 'ADMIN.USER_REGISTRATION_SUCCESS';
        this.registrationForm.reset();
        this.loadUsers();
        setTimeout(() => {
          this.showRegistrationForm = false;
          this.successMessage = '';
        }, 2000);
      },
      error: (error) => {
        this.isSubmitting = false;
        this.errorMessage = error.error?.message || 'ADMIN.USER_REGISTRATION_ERROR';
      }
    });
  }

  get username() {
    return this.registrationForm.get('username');
  }

  get email() {
    return this.registrationForm.get('email');
  }

  get password() {
    return this.registrationForm.get('password');
  }

  get firstName() {
    return this.registrationForm.get('firstName');
  }

  get lastName() {
    return this.registrationForm.get('lastName');
  }

  get role() {
    return this.registrationForm.get('role');
  }
}

