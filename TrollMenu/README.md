# TrollMenu (Paper 26.3+)

Build:  mvn clean package   (needs JDK 25 + Maven)
Install: drop target/TrollMenu-1.0.0.jar into your server's /plugins folder.

Use:  /troll            -> pick a player, then pick a prank
      /troll <name>     -> jump straight to that player's prank menu
Perm: troll.use (ops by default)

Add a prank: append a new Prank(...) to the list in Pranks.java.
