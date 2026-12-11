helm uninstall eda-stack
docker stop pgdb1
docker compose -f ../../dck-deployments/kafka-deployment.yml stop
docker compose -f ../../dck-deployments/redpanda-deployment.yml stop