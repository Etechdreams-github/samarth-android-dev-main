package samarth.mot.com.Fragment;

import android.annotation.SuppressLint;
import android.app.ProgressDialog;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.fragment.app.Fragment;
import androidx.viewpager.widget.ViewPager;

import samarth.mot.com.Adapter.ViewPagerAdapter;
import samarth.mot.com.Common.CustomViewPager;
import samarth.mot.com.Common.Session;
import samarth.mot.com.R;
import samarth.mot.com.TrainingCenterActivity;
import com.google.android.material.tabs.TabLayout;

@SuppressLint("ValidFragment")
public class CourseFragment extends Fragment {
    private TrainingCenterActivity mContext;
    private ViewPager mPager;
    private TabLayout tabLayout;
    private CustomViewPager viewPager;
    View view;
    int pageno = 0;
    ViewPagerAdapter mAdapter;

    ProgressDialog progress;
    Session sessionManager;


    public CourseFragment() {
    }

    public CourseFragment(int pageno) {
        this.pageno = pageno;
    }

    public CourseFragment newInstance() {
        return new CourseFragment();
    }

    public static CourseFragment newInstance(int position) {
        CourseFragment fragment = new CourseFragment();
        Bundle args = new Bundle();
        args.putInt("pageno", position);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            pageno = getArguments().getInt("pageno");
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        mContext = (TrainingCenterActivity) getActivity();
        view = inflater.inflate(R.layout.trainingcenter, container, false);
        sessionManager = new Session(getActivity());
        progress = new ProgressDialog(getActivity());
        TrainingCenterActivity.toolbar_tittle.setText(sessionManager.getTrainingCenterName());
        return view;
    }


    @SuppressLint("NewApi")
    @Override
    public void onViewCreated(View v, Bundle savedInstanceState) {

        mContext.mDrawerToggle = new ActionBarDrawerToggle(getActivity(),
                mContext.mDrawerLayout, mContext.toolbar, R.string.app_name,
                R.string.app_name) {

            /** Called when a drawer has settled in a completely open state. */
            public void onDrawerOpened(View drawerView) {

            }

            /** Called when a drawer has settled in a completely closed state. */
            public void onDrawerClosed(View view) {

            }
        };

        mContext.mDrawerLayout.setDrawerListener(mContext.mDrawerToggle);
        mContext.mDrawerToggle.syncState();


       /* try {
            Field f = mContext.toolbar.getClass().getDeclaredField("mTitleTextView");
            f.setAccessible(true);
            TextView titleTextView = (TextView) f.get(mContext.toolbar);
            titleTextView.setGravity(Gravity.LEFT);
            final Toolbar.LayoutParams layoutParams = (Toolbar.LayoutParams) titleTextView.getLayoutParams();
            layoutParams.width = ViewGroup.LayoutParams.MATCH_PARENT;
            mContext.toolbar.requestLayout();

        } catch (NoSuchFieldException e) {
        } catch (IllegalAccessException e) {
        }*/

        tabLayout = (TabLayout) v.findViewById(R.id.tabs);
        mAdapter = new ViewPagerAdapter(getChildFragmentManager());
        mPager = (ViewPager) v.findViewById(R.id.viewpager);
        Log.d("CourseFragment", "Setting up ViewPager with pageno: " + pageno);
        mAdapter.addFragment(new TrainingCenterDetailsTab(), "Training Center");
        mAdapter.addFragment(new TrainingInfraStructureTab(), "Training Infrastructure");

        mAdapter.addFragment(new Class_room_list_fragment(), "Classroom");
        mAdapter.addFragment(new Lab_list_fragment(), "Lab");
        // mAdapter.addFragment(new SettingsFragment(), "Settings");

        mPager.setAdapter(mAdapter);
        tabLayout.setupWithViewPager(mPager);
        Log.d("CourseFragment", "Setting current item to: " + pageno);
        mPager.setCurrentItem(pageno, false);
        mPager.addOnPageChangeListener(new ViewPager.OnPageChangeListener() {
            @Override
            public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {


            }

            @Override
            public void onPageSelected(int position) {
                try {


                } catch (Exception e) {

                }
            }

            @Override
            public void onPageScrollStateChanged(int state) {

            }
        });
    }

}
