package app.userTypes;

public class Rider extends User{
    public Rider(int id, String name, String email, String phone, String password){
        super(id, name, email, phone, password);
    }

    @Override
    public String getRole(){
        return "Rider";
    }
}
