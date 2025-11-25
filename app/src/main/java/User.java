public abstract class User {
        protected String fName, lName, email;
        protected int id;
    public User(int id, String fName, String lName,String email){
        this.fName = fName;
        this.id = id;
        this.lName = lName;
        this.email = email;
    }

    public int getId() {
        return id;
    }

    public String getfName() {
        return fName;
    }

    public String getlName() {
        return lName;
    }
    public String getEmail(){
        return email;
    }
    public void setEmail(String newEmail){email = newEmail;}

}
