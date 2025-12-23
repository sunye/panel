import { ComponentFixture, TestBed } from '@angular/core/testing';

import { TeachingUnitsManagementComponent } from './teaching-units-management.component';

describe('TeachingUnitsManagementComponent', () => {
  let component: TeachingUnitsManagementComponent;
  let fixture: ComponentFixture<TeachingUnitsManagementComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [TeachingUnitsManagementComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(TeachingUnitsManagementComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
