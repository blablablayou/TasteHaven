package com.restaurant.backend.model;

/**
 * Root of the people hierarchy.
 *
 * [MODULE 7 - Abstract Classes] Cannot be instantiated. It forces every subclass to
 *     implement {@link #getRoleTitle()} and also provides concrete behaviour
 *     (a mix of abstract and non-abstract methods).
 * [MODULE 5 - Encapsulation] The name is private and exposed through a getter only.
 * [MODULE 6 - Inheritance] Implicitly extends java.lang.Object; User extends this.
 */
public abstract class Person {

    private final String fullName;

    /** [MODULE 4 - Constructors] Protected: only subclasses may call it via super(). */
    protected Person(String fullName) {
        this.fullName = (fullName == null || fullName.isBlank()) ? "Unnamed" : fullName.trim();
    }

    /** [MODULE 1 - Designing Methods] final: subclasses may not override this method. */
    public final String getFullName() {
        return fullName;
    }

    /** [MODULE 7] Abstract method: no body, and every concrete subclass must implement it. */
    public abstract String getRoleTitle();

    /** [MODULE 9 - Polymorphism] Overrides Object.toString(). */
    @Override
    public String toString() {
        return fullName + " (" + getRoleTitle() + ")";
    }
}
