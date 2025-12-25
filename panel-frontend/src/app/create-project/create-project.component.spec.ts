import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HttpClientTestingModule } from '@angular/common/http/testing';
import { RouterTestingModule } from '@angular/router/testing';
import { FormsModule } from '@angular/forms';

import { CreateProjectComponent } from './create-project.component';
import { TeachingUnitService } from '../services/teaching-unit.service';
import { LabEvaluationService } from '../services/lab-evaluation.service';

describe('CreateProjectComponent', () => {
  let component: CreateProjectComponent;
  let fixture: ComponentFixture<CreateProjectComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [
        CreateProjectComponent,
        HttpClientTestingModule,
        RouterTestingModule,
        FormsModule
      ],
      providers: [
        TeachingUnitService,
        LabEvaluationService
      ]
    })
    .compileComponents();

    fixture = TestBed.createComponent(CreateProjectComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should initialize with step 1', () => {
    expect(component.currentStep).toBe(1);
  });

  it('should initialize with RANDOM group creation mode', () => {
    expect(component.groupCreationMode).toBe('RANDOM');
  });

  it('should initialize with default dates', () => {
    expect(component.startDate).toBeTruthy();
    expect(component.endDate).toBeTruthy();
  });

  describe('Validation', () => {
    it('should not validate step 1 without project name', () => {
      component.projectName = '';
      component.selectedTeachingUnit = 'TEST';
      component.students = [{ username: 'test', firstName: 'Test', lastName: 'User', email: 'test@test.com' }];
      
      const result = component.validateCurrentStep();
      expect(result).toBe(false);
      expect(component.error).toContain('champs obligatoires');
    });

    it('should not validate step 1 if end date is before start date', () => {
      component.projectName = 'Test Project';
      component.selectedTeachingUnit = 'TEST';
      component.students = [{ username: 'test', firstName: 'Test', lastName: 'User', email: 'test@test.com' }];
      component.startDate = '2025-12-01';
      component.endDate = '2025-11-01';
      
      const result = component.validateCurrentStep();
      expect(result).toBe(false);
      expect(component.error).toContain('date de fin');
    });

    it('should validate step 1 with correct data', () => {
      component.projectName = 'Test Project';
      component.selectedTeachingUnit = 'TEST';
      component.students = [{ username: 'test', firstName: 'Test', lastName: 'User', email: 'test@test.com' }];
      component.startDate = '2025-11-01';
      component.endDate = '2025-12-01';
      
      const result = component.validateCurrentStep();
      expect(result).toBe(true);
      expect(component.error).toBeNull();
    });
  });

  describe('Group Management', () => {
    beforeEach(() => {
      component.students = [
        { username: 'student1', firstName: 'John', lastName: 'Doe', email: 'john@test.com' },
        { username: 'student2', firstName: 'Jane', lastName: 'Smith', email: 'jane@test.com' }
      ];
      component.availableStudents = [...component.students];
    });

    it('should toggle student selection', () => {
      component.toggleStudentInGroup('student1');
      expect(component.currentGroupStudents).toContain('student1');
      
      component.toggleStudentInGroup('student1');
      expect(component.currentGroupStudents).not.toContain('student1');
    });

    it('should add manual group', () => {
      component.currentGroupName = 'Group A';
      component.currentGroupStudents = ['student1', 'student2'];
      
      component.addManualGroup();
      
      expect(component.manualGroups.length).toBe(1);
      expect(component.manualGroups[0].groupName).toBe('Group A');
      expect(component.manualGroups[0].studentUsernames).toEqual(['student1', 'student2']);
      expect(component.currentGroupName).toBe('');
      expect(component.currentGroupStudents.length).toBe(0);
    });

    it('should remove manual group', () => {
      component.manualGroups = [{
        groupName: 'Group A',
        studentUsernames: ['student1']
      }];
      component.availableStudents = [component.students[1]];
      
      component.removeManualGroup(0);
      
      expect(component.manualGroups.length).toBe(0);
      expect(component.availableStudents.length).toBe(2);
    });

    it('should not add group without name', () => {
      component.currentGroupName = '';
      component.currentGroupStudents = ['student1'];
      
      component.addManualGroup();
      
      expect(component.error).toContain('nom pour le groupe');
      expect(component.manualGroups.length).toBe(0);
    });
  });

  describe('Navigation', () => {
    it('should move to next step when validation passes', () => {
      component.projectName = 'Test';
      component.selectedTeachingUnit = 'TEST';
      component.students = [{ username: 'test', firstName: 'Test', lastName: 'User', email: 'test@test.com' }];
      component.startDate = '2025-11-01';
      component.endDate = '2025-12-01';
      component.currentStep = 1;
      
      component.nextStep();
      
      expect(component.currentStep).toBe(2);
    });

    it('should move to previous step', () => {
      component.currentStep = 2;
      
      component.previousStep();
      
      expect(component.currentStep).toBe(1);
    });
  });

  describe('Group Mode Change', () => {
    it('should reset manual groups when changing mode', () => {
      component.manualGroups = [{ groupName: 'Test', studentUsernames: ['student1'] }];
      component.students = [{ username: 'student1', firstName: 'Test', lastName: 'User', email: 'test@test.com' }];
      
      component.onGroupModeChange();
      
      expect(component.manualGroups.length).toBe(0);
      expect(component.availableStudents.length).toBe(1);
    });
  });

  describe('Form Reset', () => {
    it('should reset all form fields', () => {
      component.projectName = 'Test';
      component.selectedTeachingUnit = 'TEST';
      component.currentStep = 3;
      component.success = true;
      
      component.resetForm();
      
      expect(component.projectName).toBe('');
      expect(component.selectedTeachingUnit).toBe('');
      expect(component.currentStep).toBe(1);
      expect(component.success).toBe(false);
    });
  });
});
