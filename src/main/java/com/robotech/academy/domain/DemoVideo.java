package com.robotech.academy.domain;

/** Demo video entry; {@code youtubeId} may be empty until content is added. */
public record DemoVideo(String title, String description, String youtubeId) {
}