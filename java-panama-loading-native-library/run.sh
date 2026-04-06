#!/bin/bash

export PROJECT_NAME=${PROJECT_NAME:-"java-panama-loading-native-library"}

./build/install/$PROJECT_NAME/bin/$PROJECT_NAME "$@" 2>&1 &

sleep 3

JAVA_PID=$(jps -l | grep "rs.reza.pub" | awk '{print $1}' | head -n 1)

jcmd "$JAVA_PID" VM.dynlibs
