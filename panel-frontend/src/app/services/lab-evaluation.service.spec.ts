import { TestBed } from '@angular/core/testing';

import { LabEvaluationService } from './lab-evaluation.service';

describe('LabEvaluationService', () => {
  let service: LabEvaluationService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(LabEvaluationService);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
