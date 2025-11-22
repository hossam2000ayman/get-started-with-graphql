package org.example.getstartedwithgraphql.dto;

public class UpdateAuthorInput {
    private String firstName;
    private String lastName;

    public UpdateAuthorInput() {
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }
}
