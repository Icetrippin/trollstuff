package com.example.trollmenu;

import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.function.Consumer;

public record Prank(String name, Material icon, String description, Consumer<Player> action) {}
