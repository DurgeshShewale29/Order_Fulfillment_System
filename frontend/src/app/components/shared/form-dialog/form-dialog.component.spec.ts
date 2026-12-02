import { ComponentFixture, TestBed } from '@angular/core/testing';
import { MAT_DIALOG_DATA, MatDialogRef } from '@angular/material/dialog';
import { Observable, Subject, throwError } from 'rxjs';
import { FormDialogComponent, FormDialogData, nonZeroInteger } from './form-dialog.component';
import { ErrorToastSuppressor } from '../../../interceptors/error.interceptor';
import { testProviders } from '../../../../testing/test-providers';

describe('FormDialogComponent', () => {
  let fixture: ComponentFixture<FormDialogComponent>;
  let component: FormDialogComponent;
  let close: jasmine.Spy;

  const setup = (data: Partial<FormDialogData> = {}) => {
    close = jasmine.createSpy('close');
    TestBed.configureTestingModule({
      imports: [FormDialogComponent],
      providers: [
        ...testProviders,
        { provide: MatDialogRef, useValue: { close } },
        {
          provide: MAT_DIALOG_DATA,
          useValue: {
            title: 'Add thing',
            submitLabel: 'Create',
            fields: [{ key: 'name', label: 'Name', required: true, maxLength: 5 }],
            ...data
          } as FormDialogData
        }
      ]
    });
    fixture = TestBed.createComponent(FormDialogComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  };

  it('does not submit an invalid form and marks fields as touched', () => {
    setup();
    component.submit();
    expect(close).not.toHaveBeenCalled();
    expect(component.form.get('name')?.touched).toBeTrue();
    expect(component.errorFor(component.data.fields[0])).toBe('This field is required.');
  });

  it('closes with the form values when there is no save callback', () => {
    setup();
    component.form.patchValue({ name: 'abc' });
    component.submit();
    expect(close).toHaveBeenCalledWith({ name: 'abc' });
  });

  it('enforces max length', () => {
    setup();
    component.form.patchValue({ name: 'abcdefgh' });
    expect(component.form.invalid).toBeTrue();
    expect(component.errorFor(component.data.fields[0])).toContain('at most 5');
  });

  it('stays open and busy while saving, then closes with the saved result', () => {
    const request = new Subject<unknown>();
    setup({ save: () => request });
    component.form.patchValue({ name: 'abc' });

    component.submit();
    expect(component.saving).toBeTrue();
    expect(close).not.toHaveBeenCalled();

    request.next({ id: 9 });
    request.complete();
    expect(component.saving).toBeFalse();
    expect(close).toHaveBeenCalledWith({ id: 9 });
  });

  it('ignores a second submit while a save is in flight', () => {
    const save = jasmine.createSpy('save').and.returnValue(new Subject<unknown>());
    setup({ save });
    component.form.patchValue({ name: 'abc' });
    component.submit();
    component.submit();
    expect(save).toHaveBeenCalledTimes(1);
  });

  it('keeps the dialog open and shows the server message when the save fails', () => {
    setup({ save: () => throwError(() => new Error('A product with SKU X already exists')) as Observable<unknown> });
    component.form.patchValue({ name: 'abc' });

    component.submit();

    expect(close).not.toHaveBeenCalled();
    expect(component.saving).toBeFalse();
    expect(component.serverError).toBe('A product with SKU X already exists');
    expect(component.form.value).toEqual({ name: 'abc' });
    expect(TestBed.inject(ErrorToastSuppressor).active).toBeFalse();
  });

  it('suppresses the global error toast only while the save is running', () => {
    const request = new Subject<unknown>();
    setup({ save: () => request });
    component.form.patchValue({ name: 'abc' });
    const suppressor = TestBed.inject(ErrorToastSuppressor);

    component.submit();
    expect(suppressor.active).toBeTrue();
    request.complete();
    expect(suppressor.active).toBeFalse();
  });
});

describe('nonZeroInteger', () => {
  const check = (v: unknown) => nonZeroInteger({ value: v } as any);

  it('accepts whole numbers except zero', () => {
    expect(check(5)).toBeNull();
    expect(check(-3)).toBeNull();
  });

  it('rejects zero and fractions', () => {
    expect(check(0)).toEqual({ nonZeroInteger: true });
    expect(check(1.5)).toEqual({ nonZeroInteger: true });
  });

  it('leaves empty values to the required validator', () => {
    expect(check('')).toBeNull();
    expect(check(null)).toBeNull();
  });
});
