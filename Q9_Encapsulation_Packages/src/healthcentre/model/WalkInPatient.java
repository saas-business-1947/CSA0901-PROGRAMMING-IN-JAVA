package healthcentre.model;

public class WalkInPatient extends Patient {

    public WalkInPatient(String id, String name, int age, String phone) {
        super(id, name, age, phone);
    }

    @Override public String getCategory() { return "Walk-in"; }
}
