import { ComponentFixture, TestBed } from '@angular/core/testing';

import { Updatebookings } from './updatebookings';

describe('Updatebookings', () => {
  let component: Updatebookings;
  let fixture: ComponentFixture<Updatebookings>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Updatebookings]
    })
    .compileComponents();

    fixture = TestBed.createComponent(Updatebookings);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
