import { ComponentFixture, TestBed } from '@angular/core/testing';

import { LabEvaluationComponent } from './lab-evaluation.component';

describe('LabEvaluationComponent', () => {
  let component: LabEvaluationComponent;
  let fixture: ComponentFixture<LabEvaluationComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [LabEvaluationComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(LabEvaluationComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
