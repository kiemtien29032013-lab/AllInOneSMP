#!/usr/bin/env bash
set -e
echo "Dang build AllInOneSMP..."
mvn clean package
echo "[THANH CONG] File jar nam tai: target/AllInOneSMP-1.0.0.jar"
