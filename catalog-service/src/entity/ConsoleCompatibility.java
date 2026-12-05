package entity;

public enum ConsoleCompatibility {
    PS4,
    PS5,
    BOTH;

    public boolean supports(Platform platform) {
        if (this == BOTH) return true;
        return this.name().equals(platform.name());
    }
}
