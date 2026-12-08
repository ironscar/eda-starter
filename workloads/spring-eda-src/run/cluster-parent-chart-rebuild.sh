cd ../../helm-deployments/eda-stack
helm dependency build eda-stack-chart --skip-refresh
helm package eda-stack-chart
helm upgrade -i eda-stack -f eda-stack-chart-0.1.0.tgz
cd ../../workloads/spring-eda-src