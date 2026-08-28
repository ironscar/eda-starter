# needs to run in WSL env from repository root instead of app root
cd ../..
rm repository/spring-eda-src/spring-eda-src-v0.0.1.tar
docker save -o repository/spring-eda-src/spring-eda-src-v0.0.1:latest.tar spring-eda-src:0.0.1
cat repository/spring-eda-src/spring-eda-src-v0.0.1:latest.tar | nerdctl -n k8s.io load
kubectl delete deployment spring-eda-src
kubectl apply -f deployments/spring-eda-src/deployment.yaml
cd workloads/spring-eda-src