import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { TranslateModule } from '@ngx-translate/core';
import { HeaderComponent } from './components/header/header.component';
import { LoadingComponent } from './components/loading/loading.component';
import { LogoComponent } from './components/logo/logo.component';

@NgModule({
  declarations: [HeaderComponent, LoadingComponent, LogoComponent],
  imports: [CommonModule, RouterModule, TranslateModule],
  exports: [HeaderComponent, LoadingComponent, LogoComponent, TranslateModule],
})
export class SharedModule {}
