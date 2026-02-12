import { Component, Input } from '@angular/core';
import { fadeIn, rotateIn, scaleIn } from '@core/animations/animations';

@Component({
  selector: 'app-logo',
  templateUrl: './logo.component.html',
  styleUrls: ['./logo.component.scss'],
  animations: [fadeIn, rotateIn, scaleIn],
})
export class LogoComponent {
  @Input() size: 'small' | 'medium' | 'large' = 'medium';
  @Input() animated: boolean = true;
  @Input() showText: boolean = true;
}
