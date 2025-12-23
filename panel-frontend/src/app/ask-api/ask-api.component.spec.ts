import { ComponentFixture, TestBed } from '@angular/core/testing';

import { AskApiComponent } from './ask-api.component';

describe('AskApiComponent', () => {
  let component: AskApiComponent;
  let fixture: ComponentFixture<AskApiComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [AskApiComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(AskApiComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
