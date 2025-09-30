#!/usr/bin/env sh


mill clean 
mill app.assembly 
java -Djava.net.preferIPv4Stack=true -jar out/app/assembly.dest/out.jar
