cd ../../helm-deployments/eda-stack
helm uninstall eda-stack
helm dependency build eda-stack-chart
helm package eda-stack-chart
helm install eda-stack eda-stack-chart-0.1.0.tgz
cd ../../workloads/spring-eda-src