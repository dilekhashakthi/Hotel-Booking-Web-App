import { ComponentFixture, TestBed } from '@angular/core/testing';

import { Adminregistor } from './adminregistor';

describe('Adminregistor', () => {
  let component: Adminregistor;
  let fixture: ComponentFixture<Adminregistor>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Adminregistor]
    })
    .compileComponents();

    fixture = TestBed.createComponent(Adminregistor);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
