import { ComponentFixture, TestBed } from '@angular/core/testing';

import { CreateShipmentDialogComponent } from './create-shipment-dialog.component';

describe('CreateShipmentDialogComponent', () => {
  let component: CreateShipmentDialogComponent;
  let fixture: ComponentFixture<CreateShipmentDialogComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [CreateShipmentDialogComponent]
    })
    .compileComponents();
    
    fixture = TestBed.createComponent(CreateShipmentDialogComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
