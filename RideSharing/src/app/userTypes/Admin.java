package app.userTypes;

public class Admin extends User{
    public Admin(int id, String name, String email, String phone, String password){
        super(id, name, email, phone, password);
    }

    @Override       // overridden abstract method
    public String getRole(){
        return "Admin";
    }
}
