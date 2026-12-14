#!/bin/bash
# Jalankan FoodRescue (butuh JDK 17+ dan Maven)
cd "$(dirname "$0")"
mvn clean javafx:run
