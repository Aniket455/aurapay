package com.finpay.UserService.dto;
public class UserRegisteredEvent {
    private Long id;
    private String username;
    private String email;

    // Constructors
    public UserRegisteredEvent() {}

    public UserRegisteredEvent(Long id, String username, String email) {
        this.id = id;
        this.username = username;
        this.email = email;
    }

    // Getters and Setters
	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getUsername() {
		return username;
	}

	public void setUsername(String username) {
		this.username = username;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	@Override
	public String toString() {
		return "UserRegisteredEvent{" + "id=" + id + ", username='" + username + '\'' + ", email='" + email + '\''
				+ '}';
	}
}
