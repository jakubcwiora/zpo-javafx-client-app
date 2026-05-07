package com.project.datasource;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Random;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class DbSeeder {
	private static final Logger logger = LoggerFactory.getLogger(DbSeeder.class);
	
	private static final String[] PROJECT_NAMES = {
		"E-Commerce Platform", "Mobile App", "CRM System", "Analytics Dashboard", "Cloud Storage",
		"Social Network", "Chat Application", "Video Streaming", "AI Chatbot", "Data Pipeline",
		"Website Redesign", "API Gateway", "Machine Learning", "Blockchain", "IoT Dashboard",
		"Content Management", "Payment Gateway", "Inventory System", "HR Management", "Task Manager",
		"Email Service", "Notification Hub", "Search Engine", "Real-time Monitoring", "Customer Portal",
		"Admin Panel", "Mobile Gaming", "Fitness Tracker", "Weather App", "Recipe App",
		"Travel Planner", "Book Library", "Music Streaming", "Photo Editor", "Expense Tracker",
		"Habit Tracker", "Meditation App", "Workout Log", "Nutrition Planner", "Sleep Tracker",
		"Mood Journal", "Memory Notes", "Research Hub", "Survey Tool", "Quiz Platform",
		"Learning Management", "Code Editor", "Terminal Emulator", "Docker Manager", "Git Tool",
		"CI/CD Pipeline", "Monitoring Tool", "Logging Service", "Error Tracking", "Performance Profiler"
	};
	
	private static final String[] DESCRIPTIONS = {
		"Building a robust and scalable solution for modern business needs",
		"Developing a user-friendly interface with excellent UX design",
		"Implementing advanced features to enhance user engagement",
		"Creating a secure and reliable system with data encryption",
		"Optimizing performance for faster response times",
		"Integrating third-party services for extended functionality",
		"Implementing automated testing for quality assurance",
		"Designing database schema for efficient data management",
		"Building REST API endpoints for mobile and web clients",
		"Setting up CI/CD pipeline for continuous deployment",
		"Implementing microservices architecture",
		"Creating comprehensive documentation for developers",
		"Implementing authentication and authorization",
		"Setting up monitoring and alerting systems",
		"Building dashboard for real-time analytics",
		"Implementing caching strategy for performance",
		"Creating backup and disaster recovery plan",
		"Implementing multi-language support",
		"Building admin panel for system management",
		"Creating mobile-first responsive design"
	};
	
	private static final String[] TASK_NAMES = {
		"Design Database Schema", "Setup Development Environment", "Create API Endpoints", 
		"Build Frontend UI", "Configure Authentication", "Setup Testing Framework",
		"Write Unit Tests", "Deploy to Staging", "Code Review", "Documentation",
		"Performance Optimization", "Security Audit", "Bug Fixes", "User Research",
		"Wireframe Design", "API Integration", "Database Migration", "Backup Setup",
		"Monitoring Setup", "Team Training", "Client Presentation", "Release Planning"
	};
	
	private static final String[] TASK_DESCRIPTIONS = {
		"Complete and finalize the task",
		"Needs review before proceeding",
		"Waiting for stakeholder approval",
		"High priority - start immediately",
		"Blocked by another task",
		"Ready for development",
		"In progress - 50% complete",
		"Requires additional research",
		"Bug fix required",
		"Performance improvement needed"
	};
	
	public DbSeeder() {
	}
	
	/**
	 * Seeds the database with 300 sample projects
	 */
	public static void seedDatabase() {
		String checkQuery = "SELECT COUNT(*) as cnt FROM projekt";
		String insertQuery = "INSERT INTO projekt(nazwa, opis, dataczas_utworzenia, data_oddania) VALUES(?, ?, ?, ?)";
		
		try (Connection conn = DataSource.getConnection()) {
			// Check if database already has data
			try (var stmt = conn.prepareStatement(checkQuery);
				 var rs = stmt.executeQuery()) {
				if (rs.next() && rs.getInt("cnt") > 0) {
					logger.info("Database already contains projects. Skipping seeding.");
					return;
				}
			}
			
			// Seed 300 projects
			logger.info("Starting database seeding with 300 projects...");
			Random random = new Random(System.currentTimeMillis());
			
			try (PreparedStatement pstmt = conn.prepareStatement(insertQuery)) {
				conn.setAutoCommit(false);
				
				int batchSize = 50;
				for (int i = 1; i <= 300; i++) {
					String name = PROJECT_NAMES[random.nextInt(PROJECT_NAMES.length)] + " - " + i;
					String description = DESCRIPTIONS[random.nextInt(DESCRIPTIONS.length)];
					
					// Random creation date (within last 2 years)
					LocalDateTime createdAt = LocalDateTime.now()
						.minus(random.nextInt(730), ChronoUnit.DAYS)
						.minus(random.nextInt(1440), ChronoUnit.MINUTES);
					
					// Random delivery date (30-180 days after creation)
					LocalDate deliveryDate = createdAt
						.plus(30 + random.nextInt(150), ChronoUnit.DAYS)
						.toLocalDate();
					
					pstmt.setString(1, name);
					pstmt.setString(2, description);
					pstmt.setObject(3, createdAt);
					pstmt.setObject(4, deliveryDate);
					pstmt.addBatch();
					
					// Execute batch every 50 projects or at the end
					if (i % batchSize == 0 || i == 300) {
						pstmt.executeBatch();
						conn.commit();
						logger.info("Inserted {} projects...", i);
					}
				}
				
				conn.setAutoCommit(true);
				logger.info("Database seeding completed successfully! Inserted 300 projects.");
			} catch (SQLException e) {
				conn.rollback();
				conn.setAutoCommit(true);
				logger.error("Error during seeding, rolling back transaction", e);
				throw e;
			}
			
			// Seed tasks for all projects
			seedTasks(conn);
		} catch (SQLException e) {
			logger.error("Failed to seed database", e);
			throw new RuntimeException("Database seeding failed", e);
		}
	}
	
	/**
	 * Seeds the database with 5-10 tasks per project
	 */
	private static void seedTasks(Connection conn) {
		String selectProjectsQuery = "SELECT projekt_id FROM projekt ORDER BY projekt_id";
		String insertTaskQuery = "INSERT INTO zadanie(nazwa, opis, kolejnosc, dataczas_utworzenia, projekt_id) VALUES(?, ?, ?, ?, ?)";
		
		try {
			// Get all project IDs
			java.util.List<Integer> projektIds = new ArrayList<>();
			try (var stmt = conn.prepareStatement(selectProjectsQuery)) {
				var rs = stmt.executeQuery();
				while (rs.next()) {
					projektIds.add(rs.getInt("projekt_id"));
				}
			}
			
			logger.info("Starting to seed {} tasks for {} projects...", TASK_NAMES.length, projektIds.size());
			Random random = new Random(System.currentTimeMillis());
			
			try (PreparedStatement pstmt = conn.prepareStatement(insertTaskQuery)) {
				conn.setAutoCommit(false);
				
				int totalTasks = 0;
				int batchSize = 100;
				
				// For each project, add 5-10 random tasks
				for (Integer projektId : projektIds) {
					int numTasks = 5 + random.nextInt(6); // 5-10 tasks per project
					
					for (int taskOrder = 1; taskOrder <= numTasks; taskOrder++) {
						String taskName = TASK_NAMES[random.nextInt(TASK_NAMES.length)] + " #" + taskOrder;
						String taskDescription = TASK_DESCRIPTIONS[random.nextInt(TASK_DESCRIPTIONS.length)];
						LocalDateTime createdAt = LocalDateTime.now().minus(random.nextInt(30), ChronoUnit.DAYS);
						
						pstmt.setString(1, taskName);
						pstmt.setString(2, taskDescription);
						pstmt.setInt(3, taskOrder);
						pstmt.setObject(4, createdAt);
						pstmt.setInt(5, projektId);
						pstmt.addBatch();
						
						totalTasks++;
						
						// Execute batch every 100 tasks
						if (totalTasks % batchSize == 0) {
							pstmt.executeBatch();
							conn.commit();
							logger.info("Inserted {} tasks so far...", totalTasks);
						}
					}
				}
				
				// Execute remaining tasks
				if (totalTasks % batchSize != 0) {
					pstmt.executeBatch();
					conn.commit();
				}
				
				conn.setAutoCommit(true);
				logger.info("Task seeding completed successfully! Inserted {} tasks total.", totalTasks);
			} catch (SQLException e) {
				conn.rollback();
				conn.setAutoCommit(true);
				logger.error("Error during task seeding, rolling back transaction", e);
				throw e;
			}
		} catch (SQLException e) {
			logger.error("Failed to seed tasks", e);
			throw new RuntimeException("Task seeding failed", e);
		}
	}
}
