package app.userTypes;
import app.interfaces.Identifiable;

public abstract class User implements Identifiable{
    private final int id;       // for user id is final should not be changeable
    private String name;
    private String email;
    private String phone;
    private String password;


    public User(int id, String name, String email, String phone, String password) {

        validateId(id);             // verifies all of them if it meets the requirements

        validateEmail(email);
        validatePassword(password);

        this.id = id;
        this.name = validateName(name);
        this.email = email;
        this.phone = validatePhone(phone);
        this.password = password;
    }



    // validations method are private as it is should only invoke upon call and work in this class specifically
    private void validateId(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException("ID must be a positive number.");
        }
    }




    private String validateName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name cannot be empty.");
        }
                                        // checks for blank and if null, if all good then checks if all characters are letter A-Z, a-z / only English
                                        // if it is letter then good name is assigned

        //remove begin ending spaces and turn multiple spaces to single space
        String cleanedName = name.trim().replaceAll("\\s+", " ");

        for (int i = 0; i < cleanedName.length(); i++) {

            char ch = cleanedName.charAt(i);

            if (ch == ' ') {
                continue;
            }


            if (!Character.isLetter(ch) ) {
                throw new IllegalArgumentException("Name can only have letters (no numbers or special characters).");
            }

            if (!((ch >= 'a' && ch <= 'z') || (ch >= 'A' && ch <= 'Z'))) {
                throw new IllegalArgumentException("Name can only have English letters");
            }


        }

        return cleanedName;

    }




    private void validateEmail(String email){
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email cannot be empty.");
        }
        if (email.contains(" ")) {  // checks for spaces
            throw new IllegalArgumentException("Email cannot contain spaces.");
        }

        int index = email.indexOf('@');
        if(index <= 0 || index != email.lastIndexOf('@')){  // ensures there is only one @
            throw new IllegalArgumentException("Invalid email address.");
        }

        String username = email.substring(0, index);
        if (username.startsWith(".") || username.endsWith(".") || username.contains("..")) {
            throw new IllegalArgumentException("Invalid Gmail username format.");
        }           // cant have "." in the start, end or cant have ".."

        for (int i = 0; i < username.length(); i++) {
            char ch = username.charAt(i);
            boolean isValidChar = (ch >= 'a' && ch <= 'z') ||   // ensures it can have "." but if it dont violates the condition above
                                                                // ensure letter is a-z, A-Z or it can have 0-9 numbers
                    (ch >= 'A' && ch <= 'Z') ||
                    (ch >= '0' && ch <= '9') ||
                    ch == '.';
            if (!isValidChar) {
                throw new IllegalArgumentException("Gmail username can only contain letters, numbers, and periods.");
            }
        }


        String domain = email.substring(index +1); // extracts gmail.com and verifies if matches strictly gmail
        if(!domain.equalsIgnoreCase("gmail.com")){
            throw new IllegalArgumentException("Only Gmail addresses (@gmail.com) are allowed.");

        }
    }




    private String validatePhone(String phone){
        if (phone == null || phone.isEmpty()) {
            throw new IllegalArgumentException("Phone number cannot be empty.");
        }

        String number = phone;
        if (number.startsWith("+880")) {     // makes sure it is bangladesh phone num
                                                // checks and removes the +880 or 880 and replace with 0 and provides the number with out +880/880
            number = number.substring(1);
        }
        if (number.startsWith("880")) {
            number = "0" + number.substring(3); // from here it should have 11 digits
        }

        if (number.length() != 11) { // checks if 11 digits without +88/88 as removed but 0 stays
            throw new IllegalArgumentException("Phone number must contain exactly 11 digits.");
        }

        if (!number.startsWith("01") || number.charAt(2) < '3' || number.charAt(2) > '9') {

            //makes sure that number starts with 01 and sim code right (+880/880 is country code)

            throw new IllegalArgumentException("Invalid Bangladeshi mobile operator prefix.");
        }
        for (int i = 0; i < number.length(); i++) {

            if (number.charAt(i) < '0' || number.charAt(i) > '9') {
                                                                        // should contain digit from 0 - 9 only
                throw new IllegalArgumentException("Phone number must contain digits only.");
            }
        }


        return number;

    }




    private void validatePassword(String password) {

        if (password == null || password.isEmpty()) {
            throw new IllegalArgumentException("Password cannot be empty.");
        }

        for (int i = 0; i < password.length(); i++) {

            if (Character.isWhitespace(password.charAt(i))) {   // checks for spaces
                throw new IllegalArgumentException("Password cannot contain spaces.");
            }
        }
    }


    // getters ---------------------------

    @Override
    public int getId() {
        return this.id;
    }

    public String getName() {
        return this.name;
    }

    public String getEmail() {
        return this.email;
    }

    public String getPhone() {
        return this.phone;
    }

    // setters -----------------

    // if these are ever changes as even we practically do as well
    public void setName(String name) {

        this.name = validateName(name);
    }

    public void setEmail(String email) {
        validateEmail(email);
        this.email = email;
    }

    public void setPhone(String phone) {
        this.phone = validatePhone(phone);
    }

    public void changePassword(String newPassword) {
        validatePassword(newPassword);
        this.password = newPassword;
    }

    // pass verification
    public boolean checkPassword(String input) {
        return input != null && this.password.equals(input);
    }





    public abstract String getRole();



    @Override
    public String toString() {
        return getRole() + " - " + getName() + " (" + getId() + ")";
    }
}