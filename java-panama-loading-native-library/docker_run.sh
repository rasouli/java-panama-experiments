#!/bin/bash
IMAGE_NAME=${PROJECT_NAME:-"java-panama-loading-native-library"}
docker build . -t $IMAGE_NAME

# pass in args such as:
#  --sleep 10
# or
# --sleep 10 --lib lib/dist/hello_panama.so --function hello_panama
docker run -it --rm $IMAGE_NAME "$@"