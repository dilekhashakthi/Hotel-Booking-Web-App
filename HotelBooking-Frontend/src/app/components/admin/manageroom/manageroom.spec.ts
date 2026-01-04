import { ComponentFixture, TestBed } from '@angular/core/testing';

import { Manageroom } from './manageroom';

describe('Manageroom', () => {
  let component: Manageroom;
  let fixture: ComponentFixture<Manageroom>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Manageroom]
    })
    .compileComponents();

    fixture = TestBed.createComponent(Manageroom);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
