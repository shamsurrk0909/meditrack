package com.airtribe.meditrack.entity;

import com.airtribe.meditrack.interfaces.Searchable;
import com.airtribe.meditrack.util.Validator;

/** Common personal details of doctors and patients. */
public abstract class Person extends MedicalEntity implements Searchable {
    private static final long serialVersionUID = 1L;
    private String name;
    private int age;
    private String phone;

    protected Person(int id, String name, int age, String phone) {
        super(id);
        setName(name);
        setAge(age);
        setPhone(phone);
    }

    public String getName() { return name; }
    public int getAge() { return age; }
    public String getPhone() { return phone; }
    public void setName(String name) { this.name = Validator.text(name, "Name"); }
    public void setAge(int age) { this.age = Validator.age(age); }
    public void setPhone(String phone) { this.phone = Validator.phone(phone); }

    @Override
    public String searchText() { return getId() + " " + name + " " + phone; }

    @Override
    public String describe() {
        return "#" + getId() + " " + name + ", " + age + " yrs, " + phone;
    }
}
