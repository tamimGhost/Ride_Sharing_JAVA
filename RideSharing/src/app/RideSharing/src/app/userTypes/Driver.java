package app.userTypes;

public class Driver extends User{
    public Driver(int id, String name, String email, String phone, String password){
        super(id, name, email, phone, password);
    }

    @Override
    public String getRole(){
        return "Driver";
    }
}
