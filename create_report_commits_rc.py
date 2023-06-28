import os
import re

import gitlab
from datetime import datetime
from packaging import version


def main():
    gl = gitlab.Gitlab('https://gitlab-ecommerce.intermarche.com/',
                       private_token=os.environ.get("GITLAB_PRIVATE_TOKEN"))
    gl.auth()
    gl.enable_debug()
    android_project = gl.projects.get(166)
    branches = android_project.branches.list(search="^release", get_all=True)
    pattern = r'release/\d{1,2}\.\d{1,2}\.\d{1,2}'
    release_branches = list(filter(lambda b: re.match(pattern, b.name), branches))

    last_release_branch = get_last_branch(release_branches=release_branches)
    last_mr_created = android_project.mergerequests.list(target_branch=last_release_branch.name)[0]
    targets = get_target_branches(last_release_branch.name.split("/")[1], release_branches=release_branches)
    for target in targets:
        branch_name = last_mr_created.source_branch + "_report" + "_" + target
        last_commit = android_project.commits.get(last_mr_created.squash_commit_sha)
        android_project.branches.create({'branch': branch_name,
                                         'ref': target})
        try:
            # try to cherry-pick last commit
            last_commit.cherry_pick(branch_name)
        except:
            print(f"cherry pick failed {target}")
        finally:
            android_project.mergerequests.create({'source_branch': branch_name,
                                                  'target_branch': target,
                                                  'title': "report " + last_mr_created.title,
                                                  'assignee_id': last_mr_created.author['id'],
                                                  'allow_collaboration': True,
                                                  'squash': False
                                                  })


def get_target_branches(current_version, release_branches):
    targets = ["develop"]
    for b in release_branches:
        branch_version = b.name.split("/")[1]
        if version.parse(branch_version) > version.parse(current_version):
            targets.append(b.name)
    return targets


def get_last_branch(release_branches):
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
