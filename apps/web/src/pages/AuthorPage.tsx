import { useEffect, useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import { PublicLayout } from '../components/PublicLayout';
import { NewsletterSubscribeBox } from '../components/NewsletterSubscribeBox';
import { Card } from '../components/ui';
import { api, type ApiResponse } from '../lib/api';
import type { PostSummary } from '../lib/postApi';

interface PublicAuthor {
  id?: string;
  displayName: string;
  slug: string;
  bio: string | null;
  avatarUrl: string | null;
  socialLinks: Record<string, string>;
}

export function AuthorPage() {
  const { slug } = useParams();
  const [author, setAuthor] = useState<PublicAuthor | null>(null);
  const [posts, setPosts] = useState<PostSummary[]>([]);
  const [notFound, setNotFound] = useState(false);

  useEffect(() => {
    setNotFound(false);
    api
      .get<ApiResponse<PublicAuthor>>(`/authors/${slug}`)
      .then((res) => {
        const a = res.data.data;
        setAuthor(a);
        if (a?.id) {
          api
            .get<ApiResponse<PostSummary[]>>('/posts', { params: { page: 1, limit: 50 } })
            .then((pr) => setPosts((pr.data.data ?? []).filter((p) => p.authorId === a.id)))
            .catch(() => setPosts([]));
        }
      })
      .catch(() => setNotFound(true));
  }, [slug]);

  return (
    <PublicLayout>
      <div className="mx-auto max-w-5xl px-6 py-14">
        {notFound ? (
          <Card className="mx-auto max-w-md text-center">
            <h1 className="text-xl font-bold">Author not found</h1>
            <p className="mt-2 text-sm text-ghost-muted">No active author matches @{slug}.</p>
          </Card>
        ) : !author ? null : (
          <>
            <div className="mx-auto mb-14 flex max-w-2xl flex-col items-center space-y-4 text-center">
              <img
                src={
                  author.avatarUrl ||
                  `https://ui-avatars.com/api/?name=${encodeURIComponent(author.displayName)}&size=128`
                }
                alt={author.displayName}
                className="h-24 w-24 rounded-full border border-ghost-line object-cover shadow-sm"
              />
              <div>
                <h1 className="text-3xl font-bold tracking-tight text-ghost-ink">
                  {author.displayName}
                </h1>
                <p className="text-sm text-ghost-muted">@{author.slug}</p>
              </div>
              {author.bio && (
                <p className="max-w-lg text-sm leading-relaxed text-[#54666D]">{author.bio}</p>
              )}
              {Object.keys(author.socialLinks || {}).length > 0 && (
                <div className="flex flex-wrap justify-center gap-4 pt-1 text-sm">
                  {Object.entries(author.socialLinks).map(([label, url]) => (
                    <a
                      key={label}
                      href={url}
                      target="_blank"
                      rel="noreferrer"
                      className="capitalize text-ghost-muted hover:text-ghost-ink"
                    >
                      {label}
                    </a>
                  ))}
                </div>
              )}
            </div>

            {posts.length > 0 && (
              <div className="grid gap-10 border-t border-ghost-line pt-12 sm:grid-cols-2 lg:grid-cols-3">
                {posts.map((post) => (
                  <Link key={post.id} to={`/posts/${post.slug}`} className="group flex flex-col">
                    {post.coverImageUrl ? (
                      <div className="overflow-hidden rounded-xl bg-ghost-subtle">
                        <img
                          src={post.coverImageUrl}
                          alt={post.title}
                          loading="lazy"
                          className="aspect-[16/10] w-full object-cover transition-transform duration-500 group-hover:scale-[1.02]"
                        />
                      </div>
                    ) : (
                      <div className="aspect-[16/10] w-full rounded-xl bg-ghost-subtle" />
                    )}
                    <h2 className="mt-3.5 text-lg font-bold leading-snug group-hover:underline">
                      {post.title}
                    </h2>
                    <p className="mt-2 text-xs text-ghost-muted">{post.readingTimeMin} min read</p>
                  </Link>
                ))}
              </div>
            )}

            <NewsletterSubscribeBox />
          </>
        )}
      </div>
    </PublicLayout>
  );
}
