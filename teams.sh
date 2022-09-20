#!/bin/bash
FAILED_JOBS=""
for row in $(cat failed_jobs.json | jq -r '.[] | @base64'); do
  web_url=$(echo "${row}" | base64 --decode | jq -r ".web_url")
  stage=$(echo "${row}" | base64 --decode | jq -r ".stage")
  name=$(echo "${row}" | base64 --decode | jq -r ".name")
  FAILED_JOBS+="{'name':'❌ $name','value':'$web_url/raw'},"
  echo ${web_url##*/}
done

BRANCH=${CI_COMMIT_BRANCH}
if [ -z "$BRANCH" ]
then
  BRANCH=${CI_MERGE_REQUEST_SOURCE_BRANCH_NAME}
fi

PAYLOAD=$(cat <<-JSON
  {
    "@type": "MessageCard",
    "@context": "https://schema.org/extensions",
    "summary": "test",
    "themeColor": "FF0000",
    "title": "${CI_PROJECT_NAMESPACE}/${CI_PROJECT_NAME}",
    "sections": [
      {
        "activityTitle": "Commit ${CI_COMMIT_MESSAGE}",
        "activitySubtitle": "${CI_COMMIT_TIMESTAMP}",
        "facts": [
          ${FAILED_JOBS}
          {
            "name": "CI_PIPELINE_URL",
            "value": "${CI_PIPELINE_URL}"
          },
          {
            "name": "BRANCH",
            "value": "${BRANCH}"
          },
          {
            "name": "PIPELINE_TYPE",
            "value": "${PIPELINE_TYPE}"
          },
          {
            "name": "USER",
            "value": "${GITLAB_USER_NAME} (${GITLAB_USER_LOGIN})"
          }
      ],
      "text": "Pipeline <strong>${CI_PIPELINE_ID}</strong> has failed on branch <strong>${BRANCH}</strong> using runner <strong>${CI_RUNNER_TAGS}</strong>"
    }
    ],
    "potentialAction": [
      {
        "@type": "OpenUri",
        "name": "View logs",
        "targets": [
          {
            "os": "default",
            "uri": "http://..."
          }
        ]
      }
    ]
  }
JSON
)

echo $PAYLOAD

curl -H 'Content-Type: application/json' -d "$PAYLOAD" https://mousquetaires.webhook.office.com/webhookb2/23c1a09a-845a-4208-887d-453f02808def@ebaeb74c-eeae-40f8-b755-10b0e2bf7528/IncomingWebhook/88e032ded84c43f2af8b4d10e3715baf/00bcab1e-ccd0-41c9-8e8b-d792170e3417