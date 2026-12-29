package com.robotech.academy.config;

import com.robotech.academy.domain.Course;
import com.robotech.academy.domain.Content;
import com.robotech.academy.domain.DemoVideo;
import com.robotech.academy.domain.InternshipPolicy;
import com.robotech.academy.domain.RndProject;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Produces;
import jakarta.inject.Inject;

import java.util.List;

/**
 * Course catalogue and page content. This is read-only reference data, kept apart
 * from business logic. In a multi-tenant deployment this could be loaded from a
 * {@code content_version} table instead of code.
 *
 * <p>Academy-wide settings (name, currency, pass mark, contact, internship
 * policy) come from {@code application.properties} via
 * {@link AcademyProperties} — that file is the single source of truth, so the
 * RAG corpus and the web UI can never drift from the configured values.
 */
@ApplicationScoped
public class ContentConfig {

    @Inject
    AcademyProperties academy;

    @Produces
    @ApplicationScoped
    public Catalog catalog() {
        return new Catalog(
                List.of(
                        new Course(
                                "basic-robotics",
                                "Basic Robotics",
                                "Basic · 6 weeks",
                                "BASIC",
                                149,
                                "No experience needed. Learn electronics, sensors, motors, and programming, and build your first working robot.",
                                List.of(
                                        "Introduction to robots and their parts",
                                        "Basic electronics: circuits, voltage, current, and breadboarding",
                                        "Microcontrollers and programming with Arduino",
                                        "Sensors: ultrasonic, infrared, and light sensors",
                                        "Motors and motor drivers: DC motors and servos",
                                        "Build project: line-following robot",
                                        "Sustainable design: SDG-12 checklist (eco principles)",
                                        "Capstone: choose one — (a) Sustainability Robot (smart irrigation/lighting from reclaimed materials), (b) Waste-sorter (camera sorts demo bin), (c) Upcycled line-follower"
                                ),
                                List.of(
                                        new Course.ExamQuestion("Which unit measures electrical current?",
                                                List.of("Volt", "Ampere", "Ohm", "Watt"), 1),
                                        new Course.ExamQuestion("What is the main role of a motor driver?",
                                                List.of("Store energy", "Control motor speed and direction", "Measure distance", "Display data"), 1),
                                        new Course.ExamQuestion("An ultrasonic sensor measures distance by using:",
                                                List.of("Light intensity", "Sound echoes", "Magnetic fields", "Temperature"), 1),
                                        new Course.ExamQuestion("What is a microcontroller?",
                                                List.of("A small computer that runs a program to control hardware", "A type of battery", "A motor", "A camera lens"), 0),
                                        new Course.ExamQuestion("A servo motor is useful for:",
                                                List.of("Precise angle control", "Storing data", "Amplifying audio", "Charging batteries"), 0),
                                        new Course.ExamQuestion("Which of these chassis materials is most sustainable for a student robot?",
                                                List.of("New plastic", "Recycled cardboard", "Virgin aluminum", "3D-printed virgin PLA"), 1),
                                        new Course.ExamQuestion("In a robot that measures soil moisture, why avoid a battery with low energy density?",
                                                List.of("It needs more frequent replacement", "It costs less", "It charges faster", "It's easier to source"), 0)
                                )
                        ),
                        new Course(
                                "intermediate-robotics",
                                "Intermediate Robotics",
                                "Intermediate · 10 weeks",
                                "INTERMEDIATE",
                                349,
                                "Build on the basics with control systems, robot arm kinematics, computer vision, and ROS 2.",
                                List.of(
                                        "Python for robotics and data handling",
                                        "Control systems: PID tuning for motors and balance",
                                        "Kinematics: forward and inverse kinematics of robot arms",
                                        "Computer vision with OpenCV: color and object tracking",
                                        "ROS 2 basics: nodes, topics, and services",
                                        "ROS 2 in Gazebo / Isaac Sim simulation labs",
                                        "Capstone: autonomous robot that maps and navigates a real room, avoiding humans, with a vision task",
                                        "Sustainable design: SDG-12 checklist (eco principles)"
                                ),
                                List.of(
                                        new Course.ExamQuestion("In a PID controller, what does the 'P' term respond to?",
                                                List.of("Accumulated error", "Current error", "Rate of change of error", "Noise"), 1),
                                        new Course.ExamQuestion("Inverse kinematics is used to:",
                                                List.of("Find joint angles that reach a target position", "Measure motor heat", "Store sensor data", "Charge the robot"), 0),
                                        new Course.ExamQuestion("In ROS 2, a topic is used for:",
                                                List.of("Publish and subscribe to messages", "Storing firmware", "Powering motors", "Drawing graphics"), 0),
                                        new Course.ExamQuestion("Which OpenCV task finds objects of one color in an image?",
                                                List.of("Color thresholding", "Compression", "Printing", "Encryption"), 0),
                                        new Course.ExamQuestion("A robot arm with 3 rotating joints in a plane has how many degrees of freedom?",
                                                List.of("1", "2", "3", "6"), 2),
                                        new Course.ExamQuestion("In a ROS 2 mobile robot with a LiDAR sensor, why might you prefer a low-duty-cycle scan strategy?",
                                                List.of("Energy efficiency for battery operation", "Better angular resolution", "Easier implementation", "Higher update rate"), 0)
                                )
                        ),
                        new Course(
                                "advanced-robotics",
                                "Advanced Robotics",
                                "Advanced · 12 weeks",
                                "ADVANCED",
                                599,
                                "Autonomous mobile robots: localization and mapping (SLAM), path planning, machine learning for robots, and a capstone build.",
                                List.of(
                                        "Robot dynamics and state estimation with Kalman filters",
                                        "SLAM: mapping and localization with lidar",
                                        "Path planning: A*, RRT, and obstacle avoidance",
                                        "Deep learning for perception with PyTorch",
                                        "Reinforcement learning for robot control",
                                        "Capstone: autonomous mobile robot in simulation and on hardware",
                                        "Sustainable design: SDG-12 checklist (eco principles)"
                                ),
                                List.of(
                                        new Course.ExamQuestion("What does SLAM stand for?",
                                                List.of("Simple Length Aerial Mapping", "Simultaneous Localization and Mapping", "Sensor Line Acquisition Model", "Static Layer Analysis Method"), 1),
                                        new Course.ExamQuestion("A Kalman filter is mainly used to:",
                                                List.of("Estimate a system's state from noisy measurements", "Compress video", "Drive motors directly", "Store maps"), 0),
                                        new Course.ExamQuestion("Which algorithm is commonly used for grid-based shortest-path planning?",
                                                List.of("A*", "K-means", "Softmax", "Dropout"), 0),
                                        new Course.ExamQuestion("In reinforcement learning, the agent learns by:",
                                                List.of("Maximizing reward through trial and error", "Memorizing a fixed map", "Ignoring feedback", "Copying a human exactly"), 0),
                                        new Course.ExamQuestion("Overfitting in a neural network means:",
                                                List.of("It performs well only on training data", "It runs too fast", "It has no parameters", "It uses GPS"), 0),
                                        new Course.ExamQuestion("In a research project training a robot to sort recyclable waste, why prioritize energy-efficient perception pipelines?",
                                                List.of("Longer field deployment time", "Cheaper compute hardware", "Easier model training", "Higher accuracy"), 0)
                                )
                        )
                ),
                List.of(
                        new DemoVideo("Line-following robot demo",
                                "A basic robot tracking a black line using infrared sensors.", ""),
                        new DemoVideo("Robot arm pick-and-place",
                                "Inverse kinematics and vision used to sort colored blocks.", ""),
                        new DemoVideo("Autonomous mobile robot",
                                "Lidar mapping and path planning around obstacles.", "")
                ),
                List.of(
                        new RndProject("Swarm coordination",
                                "Multiple small robots sharing position data to complete a task together.", "Lab mentor"),
                        new RndProject("Eco waste-sorter",
                                "Mobile robot with camera sorts recyclable vs non-recyclable items.", "Lab mentor"),
                        new RndProject("Solar-charged rover",
                                "Lightweight robot with solar charging for extended field deployment.", "Lab mentor")
                ),
                new InternshipPolicy(
                        academy.internshipMinScore(),
                        academy.internshipDurationWeeks(),
                        academy.internshipStipendNote())
        );
    }

    public record Catalog(List<Course> courses, List<DemoVideo> videos, List<RndProject> rndProjects,
                         InternshipPolicy internshipPolicy) {
    }
}
