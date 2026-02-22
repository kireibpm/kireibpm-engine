KireiBPM Platform Setup tool
===

What it does?
---
**KireiBPM Platform Setup tool** sets up KireiBPM Platform before a KireiBPM runtime can be run:

* it creates the structure of the database (tables, primary / foreign keys, indices, ...)
* it inserts the default minimum data 
* it inserts the KireiBPM Engine + KireiBPM Portal minimum configuration in database
* it also allows to automatically configure a KireiBPM Tomcat bundle to run on the right database

Requirements
---
>     Java JDK 8 / 11

Running bonita-platform-setup
---
To run the tool:

* extract the Zip file
* configure access to the database in file `database.properties` at the root directory.
* run `./setup.sh [init | push | pull | configure | help]`

More details
---
See [the dedicated page](https://documentation.bonitasoft.com/bonita/latest/BonitaBPM_platform_setup) for more info
about the KireiBPM Platform Setup tool.