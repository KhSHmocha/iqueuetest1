import java.io.*;
import java.util.*;

public class AccountManager {

    public static final String FILE_NAME = "accounts.txt";

    // Create default accounts once (Role,Username,Password,Counter)
    public static void initialize() {

        File file = new File(FILE_NAME);
        if (file.exists()) return;

        try (PrintWriter pw = new PrintWriter(new FileWriter(file))) {
            pw.println("Admin,Admin1,12345,-");
            pw.println("Staff,staff1,11111,1");
            pw.println("Staff,staff2,22222,2");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Returns role if valid, null if invalid
    public static/*  */ String authenticateRole(String username, String password) {

        File f = new File(FILE_NAME);
        if (!f.exists()) return null;

        String u = (username == null) ? "" : username.trim();
        String p = (password == null) ? "" : password.trim();

        try (BufferedReader br = new BufferedReader(new FileReader(FILE_NAME))) {

            String line;
            while ((line = br.readLine()) != null) {

                line = line.trim();
                if (line.isEmpty()) continue;

                String[] d = line.split(",");
                if (d.length < 3) continue;

                String role = d[0].trim();
                String user = d[1].trim();
                String pass = d[2].trim();

                if (user.equalsIgnoreCase(u) && pass.equals(p)) {
                    return role;
                }
            }

        } catch (IOException e) {
            e.printStackTrace();
        }

        return null;
    }

    // Returns counter (string like "1","2","-")
    public static String getAssignedCounter(String username) {

        File f = new File(FILE_NAME);
        if (!f.exists()) return "-";

        String u = (username == null) ? "" : username.trim();

        try (BufferedReader br = new BufferedReader(new FileReader(FILE_NAME))) {

            String line;
            while ((line = br.readLine()) != null) {

                line = line.trim();
                if (line.isEmpty()) continue;

                String[] d = line.split(",");
                if (d.length < 2) continue;

                String user = d[1].trim();
                if (user.equalsIgnoreCase(u)) {
                    return (d.length >= 4) ? d[3].trim() : "-";
                }
            }

        } catch (IOException e) {
            e.printStackTrace();
        }

        return "-";
    }

    // ===== STAFF MANAGEMENT =====
    // Rows for JTable: Role, Username, Password, Counter
    public static List<String[]> getStaffRows() {

        List<String[]> out = new ArrayList<>();

        File f = new File(FILE_NAME);
        if (!f.exists()) return out;

        try (BufferedReader br = new BufferedReader(new FileReader(FILE_NAME))) {

            String line;
            while ((line = br.readLine()) != null) {

                line = line.trim();
                if (line.isEmpty()) continue;

                String[] d = line.split(",");
                if (d.length < 3) continue;

                String role = d[0].trim();
                String user = d[1].trim();
                String pass = d[2].trim();
                String counter = (d.length >= 4) ? d[3].trim() : "-";

                if (!role.equalsIgnoreCase("Staff")) continue;

                out.add(new String[]{ role, user, pass, counter });
            }

        } catch (IOException e) {
            e.printStackTrace();
        }

        return out;
    }

    public static boolean usernameExists(String username) {

        File f = new File(FILE_NAME);
        if (!f.exists()) return false;

        String u = (username == null) ? "" : username.trim();

        try (BufferedReader br = new BufferedReader(new FileReader(FILE_NAME))) {

            String line;
            while ((line = br.readLine()) != null) {

                line = line.trim();
                if (line.isEmpty()) continue;

                String[] d = line.split(",");
                if (d.length >= 2 && d[1].trim().equalsIgnoreCase(u)) {
                    return true;
                }
            }

        } catch (IOException e) {
            e.printStackTrace();
        }

        return false;
    }

    public static boolean addStaff(String username, String password) {

        if (username == null || password == null) return false;

        String u = username.trim();
        String p = password.trim();

        if (u.isEmpty() || p.isEmpty()) return false;
        if (usernameExists(u)) return false;

        try (PrintWriter pw = new PrintWriter(new FileWriter(FILE_NAME, true))) {
            pw.println("Staff," + u + "," + p + ",-");
            return true;
        } catch (IOException e) {
            e.printStackTrace();
        }

        return false;
    }

    // Update staff (by old username key)
    public static boolean updateStaff(String oldUsername, String newUsername, String newPassword) {

        File input = new File(FILE_NAME);
        if (!input.exists()) return false;

        File temp = new File("temp_accounts.txt");
        boolean updated = false;

        String oldU = (oldUsername == null) ? "" : oldUsername.trim();
        String newU = (newUsername == null) ? "" : newUsername.trim();
        String newP = (newPassword == null) ? "" : newPassword.trim();

        if (newU.isEmpty() || newP.isEmpty()) return false;

        // block duplicates if changing username
        if (!oldU.equalsIgnoreCase(newU) && usernameExists(newU)) return false;

        try (BufferedReader br = new BufferedReader(new FileReader(input));
             PrintWriter pw = new PrintWriter(new FileWriter(temp))) {

            String line;
            while ((line = br.readLine()) != null) {

                line = line.trim();
                if (line.isEmpty()) continue;

                String[] d = line.split(",");
                if (d.length < 3) continue;

                String role = d[0].trim();
                String user = d[1].trim();
                String pass = d[2].trim();
                String counter = (d.length >= 4) ? d[3].trim() : "-";

                if (role.equalsIgnoreCase("Staff") && user.equalsIgnoreCase(oldU)) {
                    pw.println("Staff," + newU + "," + newP + "," + counter);
                    updated = true;
                } else {
                    // normalize to 4 columns
                    pw.println(role + "," + user + "," + pass + "," + counter);
                }
            }

        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }

        if (input.delete()) temp.renameTo(input);
        return updated;
    }

    public static boolean deleteStaff(String username) {

        File input = new File(FILE_NAME);
        if (!input.exists()) return false;

        File temp = new File("temp_accounts.txt");
        boolean deleted = false;

        String u = (username == null) ? "" : username.trim();

        try (BufferedReader br = new BufferedReader(new FileReader(input));
             PrintWriter pw = new PrintWriter(new FileWriter(temp))) {

            String line;
            while ((line = br.readLine()) != null) {

                line = line.trim();
                if (line.isEmpty()) continue;

                String[] d = line.split(",");
                if (d.length < 3) continue;

                String role = d[0].trim();
                String user = d[1].trim();
                String pass = d[2].trim();
                String counter = (d.length >= 4) ? d[3].trim() : "-";

                if (role.equalsIgnoreCase("Staff") && user.equalsIgnoreCase(u)) {
                    deleted = true;
                    continue;
                }

                pw.println(role + "," + user + "," + pass + "," + counter);
            }

        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }

        if (input.delete()) temp.renameTo(input);
        return deleted;
    }

    public static boolean assignCounter(String username, String counterValue) {

        File input = new File(FILE_NAME);
        if (!input.exists()) return false;

        File temp = new File("temp_accounts.txt");
        boolean updated = false;

        String u = (username == null) ? "" : username.trim();
        String c = (counterValue == null) ? "" : counterValue.trim();

        if (c.isEmpty()) c = "-";

        try (BufferedReader br = new BufferedReader(new FileReader(input));
             PrintWriter pw = new PrintWriter(new FileWriter(temp))) {

            String line;
            while ((line = br.readLine()) != null) {

                line = line.trim();
                if (line.isEmpty()) continue;

                String[] d = line.split(",");
                if (d.length < 3) continue;

                String role = d[0].trim();
                String user = d[1].trim();
                String pass = d[2].trim();
                String counter = (d.length >= 4) ? d[3].trim() : "-";

                if (role.equalsIgnoreCase("Staff") && user.equalsIgnoreCase(u)) {
                    pw.println("Staff," + user + "," + pass + "," + c);
                    updated = true;
                } else {
                    pw.println(role + "," + user + "," + pass + "," + counter);
                }
            }

        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }

        if (input.delete()) temp.renameTo(input);
        return updated;
    }
}
