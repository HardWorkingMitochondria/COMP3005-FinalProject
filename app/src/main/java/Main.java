import java.sql.PreparedStatement;
import java.util.Scanner;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Main {
    //Global Connection for all db operations
    public static Connection conn;

    public static String validEmail(){
        Scanner input = new Scanner(System.in);
        //Define REGEX pattern
        Pattern pattern = Pattern.compile("^[A-Z0-9._%+-]+@[A-Z0-9.-]+\\.[A-Z]{2,6}$", Pattern.CASE_INSENSITIVE);
        String email;

        while(true){//loop for valid email pattern
            System.out.println("EMAIL: ");
            email = input.nextLine();

            //Check for email pattern
            Matcher matcher = pattern.matcher(email);
            if(matcher.matches()){
                return email;
            }
            else {
                System.out.println("INVALID FORMAT. TRY AGAIN");
            }
        }
    }
    public static String validDate(){
        Scanner input = new Scanner(System.in);

        //Define date pattern
        Pattern pattern = Pattern.compile("^\\d{4}-\\d{2}-\\d{2}$");
        String date;

        while(true){//loop until valid date format is entered
            System.out.println("DATE (YYYY-MM-DD): ");
            date = input.nextLine();
            Matcher matcher = pattern.matcher(date);
            if(matcher.matches()){
                return date;
            }
            else {
                System.out.println("INVALID FORMAT. TRY AGAIN");
            }
        }
    }
    public static int validInteger(){
        Scanner input = new Scanner(System.in);
        while(true){
            if(input.hasNextInt()){
                int choice = input.nextInt();
                return choice;
            }
            else{
                System.out.println("INVALID TYPE. TRY AGAIN");
                System.out.println("Enter:");
                input.nextLine();
            }
        }
    }
    public static float validFloat(){
        Scanner input = new Scanner(System.in);
        while(true){
            if(input.hasNextFloat()){
                float choice = input.nextFloat();
                return choice;
            }
            else{
                System.out.println("INVALID TYPE. TRY AGAIN");
                System.out.println("Enter:");
                input.nextLine();
            }
        }
    }

    //USER OPERATIONS
    public static void userRegistration(String first_name, String last_name, String email, String pass){
        //Prepare query
        String insert = String.format("INSERT INTO member (first_name, last_name, email, password) VALUES\n" +
                "(?, ?, ?, ?)");
        try (PreparedStatement pstmt = conn.prepareStatement(insert)) {
            //Set vales for insertion
            pstmt.setString(1,first_name);
            pstmt.setString(2,last_name);
            pstmt.setString(3,email);
            pstmt.setString(4,pass);
            //log rows changed
            int rows = pstmt.executeUpdate();
            //if 1 row is modified the query ran successfully
            if(rows > 0){
                System.out.println("USER REGISTRATION SUCCEEDED");
            }
            else{
                System.out.println("OPERATION FAILED");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    public static void updatePersonalDetails(int id, String email, String password){
        String update = String.format("UPDATE member\n" +
                "SET email=(?), password=(?)\n" +
                "WHERE member_id = (?)" );
        try (PreparedStatement pstmt = conn.prepareStatement(update)) {
            pstmt.setString(1,email);
            pstmt.setString(2,password);
            pstmt.setInt(3, id);
            int rows = pstmt.executeUpdate();
            if(rows > 0){
                System.out.println("SESSION UPDATED");
            }
            else{
                System.out.println("SESSION NOT FOUND");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    public static void createFitnessGoal(int id, String type, float targetValue, String targetDate){
        //Prepare query
        String insert = String.format("INSERT INTO goal (member_id, goal_type, target_value, target_date) VALUES\n" +
                "(?, ?, ?, ?)");
        try (PreparedStatement pstmt = conn.prepareStatement(insert)) {
            //Set vales for insertion
            pstmt.setInt(1,id);
            pstmt.setString(2,type);
            pstmt.setFloat(3,targetValue);
            pstmt.setDate(4,java.sql.Date.valueOf(targetDate));

            //log rows changed
            int rows = pstmt.executeUpdate();

            //if 1 row is modified the query ran successfully
            if(rows > 0){
                System.out.println("GOAL ADDED");
            }
            else{
                System.out.println("OPERATION FAILED");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("DATABASE EXCEPTION: 1 OR MORE VALUES ARE INVALID");
        }
    }
    public static void addMetric(int member_id,float height,float weight,float heart_rate,float body_fat){
        //Prepare query
        String insert = String.format("INSERT INTO health_metric (member_id, height, weight, heart_rate, body_fat_percentage) VALUES\n" +
                "(?, ?, ?, ?, ?)");
        try (PreparedStatement pstmt = conn.prepareStatement(insert)) {
            pstmt.setInt(1,member_id);
            pstmt.setFloat(2,height);
            pstmt.setFloat(3,weight);
            pstmt.setFloat(4,heart_rate);
            pstmt.setFloat(5,body_fat);

            int rows = pstmt.executeUpdate();

            if(rows > 0){
                System.out.println("METRIC ADDED");
            }
            else{
                System.out.println("OPERATION FAILED");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void healthHistory(int id){
        String getHealthHistory = "SELECT m.first_name, m.last_name, height, weight, heart_rate, body_fat_percentage, recorded_date\n" +
                "FROM member as m\n" +
                "JOIN health_metric as h\n" +
                "\tON m.member_id = h.member_id\n" +
                "WHERE m.member_id = (?)\n" +
                "ORDER BY recorded_date DESC\n";
        try (PreparedStatement pstmt = conn.prepareStatement(getHealthHistory)) {
            pstmt.setInt(1,id);
            java.sql.ResultSet result = pstmt.executeQuery();
            System.out.println("HEALTH HISTORY\n");
            System.out.println("RECORD DATE|MEMBER FIRST NAME|MEMBER LAST NAME|HEIGHT|WEIGHT|HEART_RATE|BODY FAT %|\n");
            while(result.next()){
                java.sql.Date date = result.getDate("recorded_date");
                String f_name = result.getString("first_name");
                String l_name = result.getString("last_name");
                float height = result.getFloat("height");
                float weight = result.getFloat("weight");
                float heart_rate = result.getFloat("heart_rate");
                float body_fat = result.getFloat("body_fat_percentage");
                System.out.printf("%s|%s|%s|%.2f|%.2f|%.2f|%.2f\n", date,f_name,l_name, height,weight,heart_rate,body_fat);//format output
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    public static void showDashBoard(int id){
        //Show members last 3 health metrics
        String getHealthHistory = "SELECT m.first_name, m.last_name, height, weight, heart_rate, body_fat_percentage, recorded_date\n" +
                "FROM member as m\n" +
                "JOIN health_metric as h\n" +
                "\tON m.member_id = h.member_id\n" +
                "WHERE m.member_id = (?)\n" +
                "ORDER BY recorded_date DESC\n"+
                "LIMIT 3;\n";
        try (PreparedStatement pstmt = conn.prepareStatement(getHealthHistory)) {
            pstmt.setInt(1,id);
            java.sql.ResultSet result = pstmt.executeQuery();
            System.out.println("LASTEST HEALTH METRICS\n");
            System.out.println("RECORD DATE|MEMBER FIRST NAME|MEMBER LAST NAME|HEIGHT|WEIGHT|HEART_RATE|BODY FAT %|\n");
            while(result.next()){
                java.sql.Date date = result.getDate("recorded_date");
                String f_name = result.getString("first_name");
                String l_name = result.getString("last_name");
                float height = result.getFloat("height");
                float weight = result.getFloat("weight");
                float heart_rate = result.getFloat("heart_rate");
                float body_fat = result.getFloat("body_fat_percentage");
                System.out.printf("%s|%s|%s|%.2f|%.2f|%.2f|%.2f\n", date,f_name,l_name, height,weight,heart_rate,body_fat);//format output
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        //show the users current unachieved goals
        String getGoals = "SELECT first_name, last_name, goal_type, target_value, target_date, is_achieved\n" +
                "FROM member as m\n" +
                "JOIN goal as g\n" +
                "\tON m.member_id = g.member_id\n" +
                "WHERE m.member_id = (?) and is_achieved = false;\n";
        try (PreparedStatement pstmt = conn.prepareStatement(getGoals)) {
            pstmt.setInt(1,id);
            java.sql.ResultSet result = pstmt.executeQuery();
            System.out.println("GOALS:\n");
            System.out.println("TARGET DATE|MEMBER FIRST NAME|MEMBER LAST NAME|GOAL TYPE|TARGET VALUE|STATUS\n");
            while(result.next()){
                java.sql.Date date = result.getDate("target_date");
                String f_name = result.getString("first_name");
                String l_name = result.getString("last_name");
                String type = result.getString("goal_type");
                float value = result.getFloat("target_value");
                boolean is_achieved = result.getBoolean("is_achieved");
                String status =  is_achieved ? "COMPLETE":"IN PROGRESS";
                System.out.printf("%s|%s|%s|%s|%.2f|%s\n", date,f_name,l_name, type, value, status);//format output
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        //show past session count
        String sessionCount = "SELECT COUNT(*) as past_count\n" +
                "FROM session_enrollment_view\n" +
                "WHERE member_id = (?) and session_date < CURRENT_DATE;";
        try (PreparedStatement pstmt = conn.prepareStatement(sessionCount)) {
            pstmt.setInt(1,id);
            java.sql.ResultSet result = pstmt.executeQuery();
            if(result.next()) {
                System.out.println("Past Session Count: " + result.getInt("past_count"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        //show upcoming sessions
        String futureSessoin = "SELECT session_date, session_name, session_type\n" +
                "FROM session_enrollment_view\n" +
                "WHERE member_id = (?) and session_date >= CURRENT_DATE;";
        try (PreparedStatement pstmt = conn.prepareStatement(futureSessoin)) {
            pstmt.setInt(1,id);
            java.sql.ResultSet result = pstmt.executeQuery();
            System.out.println("GOALS:\n");
            System.out.println("SESSION|TYPE|DATE\n");
            while(result.next()){
                java.sql.Date date = result.getDate("session_date");
                String name = result.getString("session_name");
                String type = result.getString("session_type");
                System.out.printf("%s|%s|%s\n", name,type,date);//format output
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    //TRAINER OPERATIONS
    public static void scheduleView(int trainer_id){
        String getScehdule = "SELECT session_name, session_type, session_date, room_name, start_time, end_time FROM trainer_schedule_view WHERE trainer_id = (?)";
        try (PreparedStatement pstmt = conn.prepareStatement(getScehdule)) {
            pstmt.setInt(1,trainer_id);
            java.sql.ResultSet result = pstmt.executeQuery();
            System.out.println("DATE|START TIME|END TIME|SESSION NAME|SESSION TYPE|ROOM\n");
            while(result.next()){
                java.sql.Date date = result.getDate("session_date");
                String start_time = result.getString("start_time");
                String end_time = result.getString("end_time");
                String session_name = result.getString("session_name");
                String session_type = result.getString("session_type");
                String room = result.getString("room_name");
                System.out.printf("%s|%s|%s|%s|%s|%s\n", date,start_time,end_time,session_name,session_type, room);//format output
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

    }

    public static void memberSearch(String first_name, String last_name){
        String getRecentHealth = "SELECT m.first_name, m.last_name, height, weight, heart_rate, body_fat_percentage, recorded_date\n" +
                "FROM member as m\n" +
                "JOIN health_metric as h\n" +
                "\tON m.member_id = h.member_id\n" +
                "WHERE UPPER(first_name) = UPPER(?) and UPPER(last_name) = UPPER(?)\n" +
                "ORDER BY recorded_date DESC\n" +
                "LIMIT 1;\n";
        try (PreparedStatement pstmt = conn.prepareStatement(getRecentHealth)) {
            pstmt.setString(1,first_name);
            pstmt.setString(2,last_name);
            java.sql.ResultSet result = pstmt.executeQuery();
            System.out.println("LASTEST HEALTH METRIC\n");
            System.out.println("RECORD DATE|MEMBER FIRST NAME|MEMBER LAST NAME|HEIGHT|WEIGHT|HEART_RATE|BODY FAT %|\n");
            while(result.next()){
                java.sql.Date date = result.getDate("recorded_date");
                String f_name = result.getString("first_name");
                String l_name = result.getString("last_name");
                float height = result.getFloat("height");
                float weight = result.getFloat("weight");
                float heart_rate = result.getFloat("heart_rate");
                float body_fat = result.getFloat("body_fat_percentage");
                System.out.printf("%s|%s|%s|%.2f|%.2f|%.2f|%.2f\n", date,f_name,l_name, height,weight,heart_rate,body_fat);//format output
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        //Show unachieved member goals
        String getGoals = "SELECT first_name, last_name, goal_type, target_value, target_date, is_achieved\n" +
                "FROM member as m\n" +
                "JOIN goal as g\n" +
                "\tON m.member_id = g.member_id\n" +
                "WHERE UPPER(first_name) = UPPER(?) and UPPER(last_name) = UPPER(?) and is_achieved = false;\n";
        try (PreparedStatement pstmt = conn.prepareStatement(getGoals)) {
            pstmt.setString(1,first_name);
            pstmt.setString(2,last_name);
            java.sql.ResultSet result = pstmt.executeQuery();
            System.out.println("GOALS:\n");
            System.out.println("TARGET DATE|MEMBER FIRST NAME|MEMBER LAST NAME|GOAL TYPE|TARGET VALUE|STATUS\n");
            while(result.next()){
                java.sql.Date date = result.getDate("target_date");
                String f_name = result.getString("first_name");
                String l_name = result.getString("last_name");
                String type = result.getString("goal_type");
                float value = result.getFloat("target_value");
                boolean is_achieved = result.getBoolean("is_achieved");
                String status =  is_achieved ? "COMPLETE":"IN PROGRESS";
                System.out.printf("%s|%s|%s|%s|%.2f|%s\n", date,f_name,l_name, type, value, status);//format output
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    //ADMIN OPERATIONS
    public static void createSession(String title, String type, int room,int  time, String date){
        //Prepare query
        String insert = String.format("INSERT INTO session (session_name, session_type, room_id, slot_id, session_date) VALUES\n" +
                "(?, ?, ?, ?, ?)");
        try (PreparedStatement pstmt = conn.prepareStatement(insert)) {
            pstmt.setString(1,title);
            pstmt.setString(2,type);
            pstmt.setInt(3,room);
            pstmt.setInt(4,time);
            pstmt.setDate(5, java.sql.Date.valueOf(date));

            int rows = pstmt.executeUpdate();

            if(rows > 0){
                System.out.println("SESSION ADDED");
            }
            else{
                System.out.println("OPERATION FAILED");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    public static void updateSession(int id,int  trainerID,int  roomID,int slotID,String  date){
        String update = String.format("UPDATE session\n" +
                "SET trainer_id = (?), room_id = (?), slot_id = (?),session_date = (?)\n" +
                "WHERE session_id = (?)" );
        try (PreparedStatement pstmt = conn.prepareStatement(update)) {
            pstmt.setInt(1,trainerID);
            pstmt.setInt(2,roomID);
            pstmt.setInt(3,slotID);
            pstmt.setDate(4, java.sql.Date.valueOf(date));
            pstmt.setInt(5,id);
            int rows = pstmt.executeUpdate();
            if(rows > 0){
                System.out.println("SESSION UPDATED");
            }
            else{
                System.out.println("SESSION NOT FOUND");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void deleteSession(int id){
        String getHealthHistory = "DELETE FROM SESSION WHERE session_id = (?)";

        try (PreparedStatement pstmt = conn.prepareStatement(getHealthHistory)) {
            pstmt.setInt(1,id);
            int rows = pstmt.executeUpdate();
            if(rows > 0){
                System.out.println("SESSION DELETED");
            }
            else{
                System.out.println("SESSION NOT FOUND");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    public static void viewSession(){
        String getHealthHistory = "SELECT * FROM SESSION";

        try (PreparedStatement pstmt = conn.prepareStatement(getHealthHistory)) {
            java.sql.ResultSet result = pstmt.executeQuery();
            System.out.println("SESSION ID|NAME|TRAINER ID| ROOM ID|TIME ID|DATE|TYPE\n");
            while(result.next()){
                java.sql.Date date = result.getDate("session_date");
                String name = result.getString("session_name");
                String type = result.getString("session_type");
                int sessionID = result.getInt("session_id");
                int trainerID = result.getInt("trainer_id");
                int roomID = result.getInt("room_id");
                int timeID = result.getInt("slot_id");
                System.out.printf("%d|%s|%d|%d|%d|%s|%s\n", sessionID,name,trainerID,roomID,timeID,date,type);//format output
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    //Control flows

    public static void memberMenu(Member member){
        int choice = -1;
        Scanner input = new Scanner(System.in);
        while(choice != 0) {
            System.out.println("LOGIN AS:\n" +
                    "(1) Update Profile\n" +
                    "(2) Create Fitness goal\n" +
                    "(3) Create Health Metric\n" +
                    "(4) Health History\n" +
                    "(5) Dashboard\n" +
                    "(0) Quit\n");
            System.out.println("Enter Choice:");
            choice = validInteger();
            if (choice == 1) {
                System.out.println("Enter new email:");
                String newEmail = input.nextLine();
                System.out.println("Enter new password:");
                String newPassword = input.nextLine();
                updatePersonalDetails(member.getId(), newEmail,newPassword);
            } else if (choice == 2) {
                System.out.println("Type of Goal:");
                String type = input.nextLine();
                System.out.println("Enter target value:");
                float target = validFloat();
                System.out.println("Enter target date:");
                String date = validDate();
                createFitnessGoal(member.getId(), type,target,date);
            } else if (choice == 3) {
                System.out.println("Enter height:");
                float height = validFloat();
                System.out.println("Enter weight:");
                float weight = validFloat();
                System.out.println("Enter resting heart rate (bpm):");
                float heartRate = validFloat();
                System.out.println("Enter body fat percentage:");
                float bodyFat = validFloat();
                addMetric(member.getId(), height, weight, heartRate,bodyFat);
            } else if (choice == 4) {
                healthHistory(member.getId());
            }else if (choice == 5) {
                showDashBoard(member.getId());
            }else if (choice == 0) {
                System.out.println("EXITING");
            }else {
                System.out.println("INVALID. TRY AGAIN");
            }
        }
    }
    public static void trainerMenu(Trainer trainer){
        int choice = -1;
        Scanner input = new Scanner(System.in);
        while(choice != 0) {
            System.out.println("LOGIN AS:\n" +
                    "(1) View Schedule\n" +
                    "(2) Search Member By Name\n" +
                    "(0) Quit\n");
            System.out.println("Enter Choice:");
            choice = validInteger();
            if (choice == 1) {
                scheduleView(trainer.getId());
            } else if (choice == 2) {
                System.out.println("First Name:");
                String fName = input.nextLine();
                System.out.println("Last Name:");
                String lName = input.nextLine();
                memberSearch(fName,lName);
            }
            else {
                System.out.println("INVALID. TRY AGAIN");
            }
        }
    }
    public static void adminMenu(Admin admin){
        int choice = -1;
        Scanner input = new Scanner(System.in);
        while(choice != 0) {
            System.out.println("LOGIN AS:\n" +
                    "(1) Create Session\n" +
                    "(2) Update Session\n" +
                    "(3) Cancel Session\n" +
                    "(4) View Sessions\n" +
                    "(0) Quit\n");
            System.out.println("Enter Choice:");
            choice = validInteger();
            if (choice == 1) {
                System.out.println("Enter session title:");
                String title = input.nextLine();
                System.out.println("Enter session type:");
                String type = input.nextLine();
                System.out.println("Enter room ID:");
                int roomID = validInteger();
                System.out.println("Enter time slot ID:");
                int slotID = validInteger();
                System.out.println("Enter date:");
                String date = validDate();
                createSession(title,type,roomID,slotID,date);
            } else if (choice == 2) {
                System.out.println("Enter session ID:");
                int id = validInteger();
                System.out.println("Enter trainer ID:");
                int trainerID = validInteger();
                System.out.println("Enter room ID:");
                int roomID = validInteger();
                System.out.println("Enter time slot ID:");
                int slotID = validInteger();
                System.out.println("Enter date:");
                String date = validDate();
                updateSession(id, trainerID, roomID, slotID, date);
            } else if (choice == 3) {
                System.out.println("Enter session ID:");
                int sessionID = validInteger();
                deleteSession(sessionID);
            } else if (choice == 4) {
                viewSession();
            } else {
                System.out.println("INVALID. TRY AGAIN");
            }
        }
    }

    //PROFILE RETRIEVAL
    public static Member getMember(String email, String pass){
        String getUser = "SELECT member_id, first_name,last_name FROM member WHERE email = (?) AND password = (?)";
        try (PreparedStatement pstmt = conn.prepareStatement(getUser)) {
            pstmt.setString(1,email);
            pstmt.setString(2,pass);
            java.sql.ResultSet result = pstmt.executeQuery();

            if(result.next()){
                System.out.println("PROFILE RETRIVED");
                int id = result.getInt("member_id");
                String fName = result.getString("first_name");
                String lName = result.getString("last_name");
                return new Member(id,fName,lName,email);
            }
            else{
                System.out.println("OPERATION FAILED");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
    public static Trainer getTrainer(String email, String pass){
        String getUser = "SELECT trainer_id, first_name,last_name FROM trainer WHERE email = (?) AND password = (?)";
        try (PreparedStatement pstmt = conn.prepareStatement(getUser)) {
            pstmt.setString(1,email);
            pstmt.setString(2,pass);
            java.sql.ResultSet result = pstmt.executeQuery();

            if(result.next()){//if 1 row is returned, query is successful
                System.out.println("PROFILE RETRIVED");
                int id = result.getInt("trainer_id");
                String fName = result.getString("first_name");
                String lName = result.getString("last_name");
                return new Trainer(id,fName,lName,email);
            }
            else{
                System.out.println("OPERATION FAILED");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
    public static Admin getAdmin(String email, String pass){
        String getUser = "SELECT admin_id,first_name,last_name FROM administrator WHERE email = (?) AND password = (?)";
        try (PreparedStatement pstmt = conn.prepareStatement(getUser)) {
            pstmt.setString(1,email);
            pstmt.setString(2,pass);
            java.sql.ResultSet result = pstmt.executeQuery();

            if(result.next()){//if 1 row is returned, query is successful
                System.out.println("PROFILE RETRIVED");
                int id = result.getInt("admin_id");
                String fName = result.getString("first_name");
                String lName = result.getString("last_name");
                return new Admin(id,fName,lName,email);
            }
            else{
                System.out.println("OPERATION FAILED");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
    public static void program(){
        int choice = -1;
        Scanner input = new Scanner(System.in);
        while(choice != 0) {
            System.out.println("LOGIN AS:\n" +
                    "(1) Member\n" +
                    "(2) Trainer\n" +
                    "(3) Administrator\n" +
                    "(0) Quit\n");
            System.out.println("Enter Choice:");
            choice = validInteger();
            if (choice == 1) {

                //TODO: CREATE OPTION FOR MEMBER TO CREATE TO ACCOUNT
                int memberChoice = -1;
                while(memberChoice != 0) {
                    System.out.println("LOGIN AS:\n" +
                            "(1) Login\n" +
                            "(2) Create new account\n" +
                            "(0) Quit\n");
                    System.out.println("Enter Choice:");
                    memberChoice = validInteger();
                    if (memberChoice == 1) {
                        Member member = null;
                        while (member == null) {
                            String email = validEmail();
                            System.out.println("Password: ");
                            String userPassword = input.nextLine();
                            member = getMember(email, userPassword);
                            if(member != null){
                                memberMenu(member);
                            }

                        }
                    } else if (memberChoice == 2) {
                        //CREATE NEW USER
                        System.out.println("First Name: ");
                        String fName = input.nextLine();
                        System.out.println("Last Name: ");
                        String lName = input.nextLine();
                        String email = validEmail();
                        System.out.println("Password: ");
                        String password = input.nextLine();
                        userRegistration(fName,lName,email,password);
                    }
                }

            } else if (choice == 2) {
                Trainer trainer = null;
                while (trainer == null) {
                    String email = validEmail();
                    System.out.println("Password: ");
                    String userPassword = input.nextLine();
                    trainer = getTrainer(email, userPassword);
                    if(trainer != null){
                        trainerMenu(trainer);
                    }
                }
            } else if (choice == 3) {
                Admin admin = null;
                while (admin == null) {
                    String email = validEmail();
                    System.out.println("Password: ");
                    String userPassword = input.nextLine();
                    admin = getAdmin(email, userPassword);
                    if(admin != null){
                        adminMenu(admin);
                    }

                }
            }else if (choice == 0){
                System.out.println("EXITING");
            }
            else {
                System.out.println("INVALID. TRY AGAIN");
            }
        }
    }

    public static void main(String[] args) {
        // JDBC & Database credentials: EDIT CREDENTIALS HERE
        String url = "jdbc:postgresql://localhost:5432/gym";
        String user = "postgres";
        String password = "postgres";
        //Set default choice and set up input


        //Lecture 12 code
        try { // Load PostgreSQL JDBC Driver
            Class.forName("org.postgresql.Driver");
            // Connect to the database
            conn = DriverManager.getConnection(url, user, password);
            if (conn != null) {
                //Main program loop
                System.out.println("Connected to PostgreSQL successfully!");
                program();
            } else {
                System.out.println("Failed to establish connection.");
            } // Close the connection (in a real scenario, do this in a finally)
            conn.close();
        }
        catch (ClassNotFoundException | SQLException e) {
            e.printStackTrace();
        }
    }
}