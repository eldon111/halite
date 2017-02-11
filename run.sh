#!/bin/bash

cp build/libs/halite-my-bot*.jar ./halite-my-bot.jar
cp build/libs/halite-random-bot*.jar ./halite-random-bot.jar
./halite -d "30 30" "java -jar halite-my-bot.jar" "java -jar halite-random-bot.jar" $@
