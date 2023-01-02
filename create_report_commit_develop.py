import os
import re

import gitlab
from datetime import datetime


def main():
    gl = gitlab.Gitlab('https://gitlab-ecommerce.intermarche.com',
                       private_token=os.environ.get("GITLAB_PRIVATE_TOKEN"))
    gl.auth()
    gl.enable_debug()
    android_project = gl.projects.get(166)
    last_release_branch = get_last_branch(android_project)
    last_mr_created = android_project.mergerequests.list(target_branch=last_release_branch.name)[0]
    branch_name = last_mr_created.source_branch + "_report"
    last_commit = android_project.commits.get(last_mr_created.squash_commit_sha)

    android_project.branches.create({'branch': branch_name,
                                     'ref': 'develop'})
    try:
        # try to cherry-pick last commit
        last_commit.cherry_pick(branch_name)
    except:
        print("cherry pick failed")
    finally:
        android_project.mergerequests.create({'source_branch': branch_name,
                                              'target_branch': 'develop',
                                              'title': "report " + last_mr_created.title,
                                              'assignee_id': last_mr_created.author['id'],
                                              'allow_collaboration': True,
                                              'squash': False
                                              })


def get_last_branch(project):
    branches = project.branches.list(search="^release", get_all=True)
    pattern = r'release/\d{1,2}\.\d{1,2}\.\d{1,2}'

    release_branches = list(filter(lambda b: re.match(pattern, b.name), branches))

    max_committed_date = None
    last_release = None
    for b in release_branches:
        committed_date = datetime.fromisoformat(b.commit["created_at"])
        if max_committed_date is None or committed_date > max_committed_date:
            max_committed_date = committed_date
            last_release = b

    return last_release


if __name__ == "__main__":
    main()
