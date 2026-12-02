package hu.szatomi.votes;

import java.time.LocalDate;

public class Vote {
    private final String id;
    private final String firstName;
    private final String lastName;
    private final LocalDate birthday;
    private final String address;
    private final String votedParty;

    public Vote(String id, String firstName, String lastName, String birthday, String address, String votedParty) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.birthday = LocalDate.parse(birthday);
        this.address = address;
        this.votedParty = votedParty;
    }

    public String getId() {
        return id;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public LocalDate getBirthday() {
        return birthday;
    }

    public String getAddress() {
        return address;
    }

    public String getVotedParty() {
        return votedParty;
    }

    public String getTown() {
        return address.split(",")[0].strip();
    }
}
