package se425.prijavakvarova;

public class ReportForm {
    private String title = "";
    private String description = "";
    private String location = "";

    public String getTitle() {
        return title;
    }
    public void setTitle(String title) {
        if (title == null) {
            this.title = "";
        } else {
            this.title = title.strip();
        }
    }
    public String getDescription() {
        return description;
    }
    public void setDescription(String description) {
        if (description == null) {
            this.description = "";
        } else {
            this.description = description.strip();
        }
    }
    public String getLocation() {
        return location;
    }
    public void setLocation(String location) {
        if (location == null) {
            this.location = "";
        } else {
            this.location = location.strip();
        }
    }
}
