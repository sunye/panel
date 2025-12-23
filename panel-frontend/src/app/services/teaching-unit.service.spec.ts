import { TestBed } from '@angular/core/testing';

import { TeachingUnitService } from './teaching-unit.service';

describe('TeachingUnitService', () => {
  let service: TeachingUnitService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(TeachingUnitService);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
