package com.cca.HCL.order.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "admins")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Admin {
	 @Id
	    @GeneratedValue(strategy = GenerationType.IDENTITY)
	    private Long adminId;

	    private String adminName;
	    private String adminMail;
	    private String adminNumber;
	    private String adminAddress;
	    
	    @OneToOne
	    private User user;
}