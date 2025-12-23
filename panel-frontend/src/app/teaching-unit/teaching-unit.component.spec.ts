import { ComponentFixture, TestBed } from '@angular/core/testing';

import { TeachingUnitComponent } from './teaching-unit.component';

describe('TeachingUnitComponent', () => {
  let component: TeachingUnitComponent;
  let fixture: ComponentFixture<TeachingUnitComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [TeachingUnitComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(TeachingUnitComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
