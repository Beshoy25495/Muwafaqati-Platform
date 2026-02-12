import { Component, Input, Output, EventEmitter } from '@angular/core';

@Component({
  selector: 'app-sidebar',
  templateUrl: './sidebar.component.html',
  styleUrls: ['./sidebar.component.scss']
})
export class SidebarComponent {
  @Input() isOpen = false;
  @Output() closeSidebar = new EventEmitter<void>();

  menuItems = [
    { label: 'Dashboard', route: '/dashboard', icon: 'dashboard' },
    { label: 'Workflows', route: '/workflows', icon: 'workflow' },
    { label: 'Users', route: '/users', icon: 'users' },
    { label: 'Reports', route: '/reports', icon: 'reports' }
  ];

  close(): void {
    this.closeSidebar.emit();
  }
}

