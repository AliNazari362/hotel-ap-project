public enum Response {
    NOT_FOUND,
    DUPLICATE_ID,
    PERMISSION_DENIED,
    SUCCESS,
    INVALID_PASS,
    NOT_ALLOWED;

    @Override
    public String toString() {
        return name().toLowerCase().replace("_", "-");
    }
}