import { ComponentFixture, TestBed } from '@angular/core/testing';

import { TransferComponent } from './transfers';

describe('TransferComponent', () => {
  let component: TransferComponent;
  let fixture: ComponentFixture<TransferComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [TransferComponent],
    }).compileComponents();

    fixture = TestBed.createComponent(TransferComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should render the transfer page heading and status', () => {
    const nativeElement = fixture.nativeElement as HTMLElement;

    expect(nativeElement.querySelector('h1')?.textContent).toContain('Transfer');
    expect(nativeElement.querySelector('.eyebrow')?.textContent).toContain('Coming Soon');
    expect(nativeElement.querySelector('h2')?.textContent).toContain('Page under construction');
  });
});
