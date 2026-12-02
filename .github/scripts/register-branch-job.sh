#!/usr/bin/env bash
set -euo pipefail

if [[ ! "$IMAGE_SHA" =~ ^[0-9a-f]{40}$ ]]; then
  echo "Expected a full 40-character commit SHA, got: $IMAGE_SHA" >&2
  exit 1
fi

definition_name="${BATCH_JOB_DEFINITION##*/}"
if [[ "$definition_name" == *:* ]]; then
  definition_selector=(--job-definitions "$BATCH_JOB_DEFINITION")
else
  definition_selector=(--job-definition-name "$definition_name")
fi
definition=$(aws batch describe-job-definitions "${definition_selector[@]}" --status ACTIVE \
  | jq -e '.jobDefinitions | sort_by(.revision) | last // error("No active Batch job definition found")')
image=$(jq -er '.containerProperties.image' <<< "$definition")
if [[ ! "$image" =~ ^([0-9]{12})\.dkr\.ecr\.[a-z0-9-]+\.amazonaws\.com/vol-qa/vft: ]]; then
  echo "Unexpected Batch job image: $image" >&2
  exit 1
fi
registry_id="${BASH_REMATCH[1]}"
repository="${image%:*}"
repository_name="${repository#*/}"
if ! digest=$(aws ecr describe-images --registry-id "$registry_id" --repository-name "$repository_name" \
  --image-ids "imageTag=sha-$IMAGE_SHA" --query 'imageDetails[0].imageDigest' --output text); then
  echo "Unable to resolve sha-$IMAGE_SHA in ECR. Build and push this commit before running the tests." >&2
  exit 1
fi
if [[ ! "$digest" =~ ^sha256:[0-9a-f]{64}$ ]]; then
  echo "No image digest found for sha-$IMAGE_SHA" >&2
  exit 1
fi

request=$(jq -c --arg name "$DEFINITION_NAME" --arg image "$repository@$digest" '
  {jobDefinitionName: $name, type, parameters, schedulingPriority, retryStrategy,
   containerProperties, timeout, platformCapabilities, propagateTags}
  | with_entries(select(.value != null))
  | .containerProperties.image = $image
' <<< "$definition")
arn=$(aws batch register-job-definition --cli-input-json "$request" --query jobDefinitionArn --output text)
echo "job_definition=$arn" >> "$GITHUB_OUTPUT"
echo "Using $repository@$digest (commit $IMAGE_SHA)" >> "$GITHUB_STEP_SUMMARY"
