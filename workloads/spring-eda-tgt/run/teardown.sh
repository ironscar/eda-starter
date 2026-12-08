helm uninstall eda-stack
docker stop pgdb1
docker compose -f ../../dck-deployments/kafka-deployment.yml stop