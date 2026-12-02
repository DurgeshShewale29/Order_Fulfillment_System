import { ComponentFixture, TestBed } from '@angular/core/testing';
import { MAT_DIALOG_DATA, MatDialogRef } from '@angular/material/dialog';
import { CreateShipmentDialogComponent } from './create-shipment-dialog.component';
import { testProviders } from '../../../../testing/test-providers';

describe('CreateShipmentDialogComponent', () => {
  let component: CreateShipmentDialogComponent;
  let fixture: ComponentFixture<CreateShipmentDialogComponent>;
  let close: jasmine.Spy;

  beforeEach(async () => {
    close = jasmine.createSpy('close');
    await TestBed.configureTestingModule({
      imports: [CreateShipmentDialogComponent],
      providers: [
        ...testProviders,
        { provide: MatDialogRef, useValue: { close } },
        { provide: MAT_DIALOG_DATA, useValue: { orderNumber: 'ORD-1' } }
      ]
    }).compileComponents();

    fixture = TestBed.createComponent(CreateShipmentDialogComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('requires a carrier and a tracking number', () => {
    component.submit();
    expect(close).not.toHaveBeenCalled();
    expect(component.form.invalid).toBeTrue();
  });

  it('closes with the carrier and tracking number once both are filled in', () => {
    component.form.setValue({ carrier: 'DHL', trackingNumber: 'TRK123' });
    component.submit();
    expect(close).toHaveBeenCalledWith({ carrier: 'DHL', trackingNumber: 'TRK123' });
  });
});
