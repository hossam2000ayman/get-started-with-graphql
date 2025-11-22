package org.example.getstartedwithgraphql.dto;

public class CreateAuthorInput {
    private String firstName;
    private String lastName;

    public CreateAuthorInput() {}

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
}
