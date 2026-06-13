public class Comment {

    private String comment;
    private Guest guest;
    private Resource resource;

    public Comment(String comment, Guest guest, Resource resource) {
        this.comment = comment;
        this.guest = guest;
        this.resource = resource;
    }
}
