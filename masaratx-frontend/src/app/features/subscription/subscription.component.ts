import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { SubscriptionService } from '@core/services/subscription.service';
import { SubscriptionPlan } from '@core/models/subscription.model';
import { fadeIn, scaleIn, slideUp, bounceIn } from '@core/animations/animations';

@Component({
  selector: 'app-subscription',
  templateUrl: './subscription.component.html',
  styleUrls: ['./subscription.component.scss'],
  animations: [fadeIn, scaleIn, slideUp, bounceIn]
})
export class SubscriptionComponent implements OnInit {
  subscriptionForm: FormGroup;
  isLoading = false;
  isSubmitted = false;
  errorMessage = '';
  successMessage = '';
  plans = [
    { value: SubscriptionPlan.BASIC, name: 'SUBSCRIPTION.PLANS.BASIC', price: '$99', features: ['SUBSCRIPTION.FEATURES.BASIC_1', 'SUBSCRIPTION.FEATURES.BASIC_2', 'SUBSCRIPTION.FEATURES.BASIC_3'] },
    { value: SubscriptionPlan.PROFESSIONAL, name: 'SUBSCRIPTION.PLANS.PROFESSIONAL', price: '$299', features: ['SUBSCRIPTION.FEATURES.PROFESSIONAL_1', 'SUBSCRIPTION.FEATURES.PROFESSIONAL_2', 'SUBSCRIPTION.FEATURES.PROFESSIONAL_3'] },
    { value: SubscriptionPlan.ENTERPRISE, name: 'SUBSCRIPTION.PLANS.ENTERPRISE', price: 'Custom', features: ['SUBSCRIPTION.FEATURES.ENTERPRISE_1', 'SUBSCRIPTION.FEATURES.ENTERPRISE_2', 'SUBSCRIPTION.FEATURES.ENTERPRISE_3'] }
  ];

  constructor(
    private fb: FormBuilder,
    private subscriptionService: SubscriptionService,
    public router: Router
  ) {
    this.subscriptionForm = this.fb.group({
      companyName: ['', [Validators.required, Validators.minLength(2)]],
      companyEmail: ['', [Validators.required, Validators.email]],
      contactPerson: ['', [Validators.required]],
      phoneNumber: ['', [Validators.required]],
      address: [''],
      numberOfUsers: [10, [Validators.required, Validators.min(1)]],
      planType: [SubscriptionPlan.BASIC, [Validators.required]],
      message: ['']
    });
  }

  ngOnInit(): void {}

  onSubmit(): void {
    if (this.subscriptionForm.invalid) {
      return;
    }

    this.isLoading = true;
    this.errorMessage = '';
    this.successMessage = '';

    const subscriptionData = this.subscriptionForm.value;
    this.subscriptionService.createSubscriptionRequest(subscriptionData).subscribe({
      next: () => {
        this.isLoading = false;
        this.isSubmitted = true;
        this.successMessage = 'SUBSCRIPTION.SUCCESS_MESSAGE';
      },
      error: (error) => {
        this.isLoading = false;
        this.errorMessage = error.error?.message || 'SUBSCRIPTION.ERROR_MESSAGE';
      }
    });
  }

  get companyName() {
    return this.subscriptionForm.get('companyName');
  }

  get companyEmail() {
    return this.subscriptionForm.get('companyEmail');
  }

  get contactPerson() {
    return this.subscriptionForm.get('contactPerson');
  }

  get phoneNumber() {
    return this.subscriptionForm.get('phoneNumber');
  }

  get numberOfUsers() {
    return this.subscriptionForm.get('numberOfUsers');
  }

  get planType() {
    return this.subscriptionForm.get('planType');
  }
}

